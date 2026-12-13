import { Hono } from 'hono'
import {
  firebaseAuth,
  type FirebaseUser,
} from '../middleware/firebase-auth'
import { isRecord } from '../utils/validation'
import { calculateNextDate } from '../utils/dates'

type AppEnv = {
  Bindings: Env
  Variables: {
    firebaseUser: FirebaseUser
  }
}

type CareRecordRow = {
  carerecordID: string
  plantid: string
  type: string
  occurred_at: string
  note: string | null
  created_at: string
  updated_at: string
  deleted_at: string | null
  version: number
}

const CARE_TYPES = [
  'watering',
  'fertilizing',
  'repotting',
  'pruning',
  'other',
] as const

type CareType = typeof CARE_TYPES[number]

function isCareType(value: unknown): value is CareType {
  return (
    typeof value === 'string' &&
    CARE_TYPES.includes(value as CareType)
  )
}

function toCareRecordResponse(record: CareRecordRow) {
  return {
    careRecordId: record.carerecordID,
    plantId: record.plantid,
    type: record.type,
    occurredAt: record.occurred_at,
    note: record.note,
    createdAt: record.created_at,
    updatedAt: record.updated_at,
    version: record.version,
  }
}

const careRecords = new Hono<AppEnv>()

// Проверка авторизации
careRecords.use('*', firebaseAuth)

// Получение истории ухода за растением
careRecords.get('/plants/:plantId/care-records', async (c) => {
  const { uid } = c.get('firebaseUser')
  const plantId = c.req.param('plantId')

  // Проверяем принадлежность растения пользователю
  const plant = await c.env.DB.prepare(`
    SELECT plantID
    FROM plants
    WHERE plantID = ?
      AND userid = ?
      AND deleted_at IS NULL
  `)
    .bind(plantId, uid)
    .first<{ plantID: string }>()

  if (!plant) {
    return c.json({
      error: {
        code: 'NOT_FOUND',
        message: 'Plant not found',
      },
    }, 404)
  }

  const result = await c.env.DB.prepare(`
    SELECT *
    FROM care_records
    WHERE plantid = ?
      AND deleted_at IS NULL
    ORDER BY occurred_at DESC
  `)
    .bind(plantId)
    .all<CareRecordRow>()

  return c.json({
    items: result.results.map(toCareRecordResponse),
  })
})

// Добавление записи об уходе
careRecords.post('/plants/:plantId/care-records', async (c) => {
  const { uid } = c.get('firebaseUser')
  const plantId = c.req.param('plantId')

  const body: unknown = await c.req.json().catch(() => null)

  if (
    !isRecord(body) ||
    !isCareType(body.type) ||
    typeof body.occurredAt !== 'string' ||
    !Number.isFinite(Date.parse(body.occurredAt))
  ) {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'Invalid care record data',
      },
    }, 400)
  }

  const noteValue = body.note

  if (
    noteValue !== undefined &&
    noteValue !== null &&
    (
      typeof noteValue !== 'string' ||
      noteValue.length > 2000
    )
  ) {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'Invalid note',
      },
    }, 400)
  }

  const plant = await c.env.DB.prepare(`
    SELECT plantID
    FROM plants
    WHERE plantID = ?
      AND userid = ?
      AND deleted_at IS NULL
  `)
    .bind(plantId, uid)
    .first<{ plantID: string }>()

  if (!plant) {
    return c.json({
      error: {
        code: 'NOT_FOUND',
        message: 'Plant not found',
      },
    }, 404)
  }

  const recordId = crypto.randomUUID()
  const now = new Date().toISOString()
  const occurredAt = new Date(body.occurredAt).toISOString()

  const note =
    typeof noteValue === 'string'
      ? noteValue.trim() || null
      : null

  await c.env.DB.prepare(`
    INSERT INTO care_records (
      careRecordID,
      plantid,
      type,
      occurred_at,
      note,
      created_at,
      updated_at,
      deleted_at,
      version
    )
    VALUES (?, ?, ?, ?, ?, ?, ?, NULL, 1)
  `)
    .bind(
      recordId,
      plantId,
      body.type,
      occurredAt,
      note,
      now,
      now,
    )
    .run()

  // Автоматический пересчёт расписания ухода
  if (
    body.type === 'watering' ||
    body.type === 'fertilizing'
  ) {
    const schedule = await c.env.DB.prepare(`
      SELECT
        watering_interval_days,
        fertilizing_interval_days
      FROM care_schedules
      WHERE plantid = ?
        AND enabled = 1
    `)
      .bind(plantId)
      .first<{
        watering_interval_days: number | null
        fertilizing_interval_days: number | null
      }>()

    if (schedule) {
      const interval =
        body.type === 'watering'
          ? schedule.watering_interval_days
          : schedule.fertilizing_interval_days

      if (interval !== null) {
        const nextDate = calculateNextDate(
          occurredAt,
          interval,
        )

        if (body.type === 'watering') {
          await c.env.DB.prepare(`
            UPDATE care_schedules
            SET next_watering_at = ?,
                updated_at = ?,
                version = version + 1
            WHERE plantid = ?
              AND enabled = 1
          `)
            .bind(nextDate, now, plantId)
            .run()
        } else {
          await c.env.DB.prepare(`
            UPDATE care_schedules
            SET next_fertilizing_at = ?,
                updated_at = ?,
                version = version + 1
            WHERE plantid = ?
              AND enabled = 1
          `)
            .bind(nextDate, now, plantId)
            .run()
        }
      }
    }
  }

  const record = await c.env.DB.prepare(`
    SELECT *
    FROM care_records
    WHERE careRecordID = ?
  `)
    .bind(recordId)
    .first<CareRecordRow>()

  if (!record) {
    return c.json({
      error: {
        code: 'INTERNAL_ERROR',
        message: 'Failed to create care record',
      },
    }, 500)
  }

  return c.json(toCareRecordResponse(record), 201)
})

// Редактирование записи об уходе
careRecords.patch('/care-records/:id', async (c) => {
  const { uid } = c.get('firebaseUser')
  const recordId = c.req.param('id')

  const body: unknown = await c.req.json().catch(() => null)

  if (!isRecord(body)) {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'Invalid request body',
      },
    }, 400)
  }

  const updates: string[] = []
  const values: (string | null)[] = []

  if ('type' in body) {
    if (!isCareType(body.type)) {
      return c.json({
        error: {
          code: 'VALIDATION_ERROR',
          message: 'Invalid care type',
        },
      }, 400)
    }

    updates.push('type = ?')
    values.push(body.type)
  }

  if ('occurredAt' in body) {
    if (
      typeof body.occurredAt !== 'string' ||
      !Number.isFinite(Date.parse(body.occurredAt))
    ) {
      return c.json({
        error: {
          code: 'VALIDATION_ERROR',
          message: 'Invalid date',
        },
      }, 400)
    }

    updates.push('occurred_at = ?')
    values.push(new Date(body.occurredAt).toISOString())
  }

  if ('note' in body) {
    if (
      body.note !== null &&
      (
        typeof body.note !== 'string' ||
        body.note.length > 2000
      )
    ) {
      return c.json({
        error: {
          code: 'VALIDATION_ERROR',
          message: 'Invalid note',
        },
      }, 400)
    }

    updates.push('note = ?')
    values.push(
      typeof body.note === 'string'
        ? body.note.trim() || null
        : null
    )
  }

  if (updates.length === 0) {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'No fields to update',
      },
    }, 400)
  }

  const now = new Date().toISOString()

  const record = await c.env.DB.prepare(`
    UPDATE care_records
    SET ${updates.join(', ')},
        updated_at = ?,
        version = version + 1
    WHERE careRecordID = ?
      AND deleted_at IS NULL
      AND plantid IN (
        SELECT plantID
        FROM plants
        WHERE userid = ?
          AND deleted_at IS NULL
      )
    RETURNING *
  `)
    .bind(...values, now, recordId, uid)
    .first<CareRecordRow>()

  if (!record) {
    return c.json({
      error: {
        code: 'NOT_FOUND',
        message: 'Care record not found',
      },
    }, 404)
  }

  return c.json(toCareRecordResponse(record))
})

// Мягкое удаление записи об уходе
careRecords.delete('/care-records/:id', async (c) => {
  const { uid } = c.get('firebaseUser')
  const recordId = c.req.param('id')

  const now = new Date().toISOString()

  const deleted = await c.env.DB.prepare(`
    UPDATE care_records
    SET deleted_at = ?,
        updated_at = ?,
        version = version + 1
    WHERE careRecordID = ?
      AND deleted_at IS NULL
      AND plantid IN (
        SELECT plantID
        FROM plants
        WHERE userid = ?
          AND deleted_at IS NULL
      )
    RETURNING carerecordID
  `)
    .bind(now, now, recordId, uid)
    .first<{ carerecordID: string }>()

  if (!deleted) {
    return c.json({
      error: {
        code: 'NOT_FOUND',
        message: 'Care record not found',
      },
    }, 404)
  }

  return c.body(null, 204)
})

export default careRecords