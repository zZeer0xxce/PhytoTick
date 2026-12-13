import { Hono } from 'hono'
import {
  firebaseAuth,
  type FirebaseUser,
} from '../middleware/firebase-auth'
import { isRecord, isValidInterval } from '../utils/validation'
import { calculateNextDate } from '../utils/dates'

type AppEnv = {
  Bindings: Env
  Variables: {
    firebaseUser: FirebaseUser
  }
}

type CareScheduleRow = {
  carescheduleID: string
  plantid: string
  watering_interval_days: number | null
  fertilizing_interval_days: number | null
  next_watering_at: string | null
  next_fertilizing_at: string | null
  enabled: number
  created_at: string
  updated_at: string
  version: number
}

function toScheduleResponse(schedule: CareScheduleRow) {
  return {
    careScheduleId: schedule.carescheduleID,
    plantId: schedule.plantid,
    wateringIntervalDays: schedule.watering_interval_days,
    fertilizingIntervalDays: schedule.fertilizing_interval_days,
    nextWateringAt: schedule.next_watering_at,
    nextFertilizingAt: schedule.next_fertilizing_at,
    enabled: schedule.enabled === 1,
    createdAt: schedule.created_at,
    updatedAt: schedule.updated_at,
    version: schedule.version,
  }
}

const careSchedules = new Hono<AppEnv>()

// Проверка авторизации
careSchedules.use('*', firebaseAuth)

// GET — получение расписания растения
careSchedules.get('/plants/:plantId/schedule', async (c) => {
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

  const schedule = await c.env.DB.prepare(`
    SELECT *
    FROM care_schedules
    WHERE plantid = ?
  `)
    .bind(plantId)
    .first<CareScheduleRow>()

  return c.json({
    schedule: schedule
      ? toScheduleResponse(schedule)
      : null,
  })
})

// PUT — создание или обновление расписания
careSchedules.put('/plants/:plantId/schedule', async (c) => {
  const { uid } = c.get('firebaseUser')
  const plantId = c.req.param('plantId')

  const body: unknown = await c.req.json().catch(() => null)

  if (
    !isRecord(body) ||
    !('wateringIntervalDays' in body) ||
    !('fertilizingIntervalDays' in body)
  ) {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'Invalid schedule data',
      },
    }, 400)
  }

  const wateringInterval = body.wateringIntervalDays
  const fertilizingInterval = body.fertilizingIntervalDays

  if (
    !isValidInterval(wateringInterval) ||
    !isValidInterval(fertilizingInterval) ||
    (
      wateringInterval === null &&
      fertilizingInterval === null
    )
  ) {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'Intervals must be between 1 and 365 days',
      },
    }, 400)
  }

  const enabled = body.enabled === undefined
    ? true
    : body.enabled

  if (typeof enabled !== 'boolean') {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'Enabled must be a boolean',
      },
    }, 400)
  }

  // Проверяем принадлежность растения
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

  const now = new Date()
  const nowISO = now.toISOString()

  // Рассчитываем следующие даты ухода
  const nextWateringAt = wateringInterval === null
    ? null
    : calculateNextDate(nowISO, wateringInterval)

  const nextFertilizingAt = fertilizingInterval === null
    ? null
    : calculateNextDate(nowISO, fertilizingInterval)

  const scheduleId = crypto.randomUUID()

  // Создаём или обновляем расписание
  const schedule = await c.env.DB.prepare(`
    INSERT INTO care_schedules (
      careScheduleID,
      plantid,
      watering_interval_days,
      fertilizing_interval_days,
      next_watering_at,
      next_fertilizing_at,
      enabled,
      created_at,
      updated_at,
      version
    )
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 1)

    ON CONFLICT(plantid) DO UPDATE SET
      watering_interval_days = excluded.watering_interval_days,
      fertilizing_interval_days = excluded.fertilizing_interval_days,
      next_watering_at = excluded.next_watering_at,
      next_fertilizing_at = excluded.next_fertilizing_at,
      enabled = excluded.enabled,
      updated_at = excluded.updated_at,
      version = care_schedules.version + 1

    RETURNING *
  `)
    .bind(
      scheduleId,
      plantId,
      wateringInterval,
      fertilizingInterval,
      nextWateringAt,
      nextFertilizingAt,
      enabled ? 1 : 0,
      nowISO,
      nowISO,
    )
    .first<CareScheduleRow>()

  if (!schedule) {
    return c.json({
      error: {
        code: 'INTERNAL_ERROR',
        message: 'Failed to save schedule',
      },
    }, 500)
  }

  return c.json(toScheduleResponse(schedule))
})

// DELETE — отключение расписания
careSchedules.delete('/plants/:plantId/schedule', async (c) => {
  const { uid } = c.get('firebaseUser')
  const plantId = c.req.param('plantId')

  const now = new Date().toISOString()

  const schedule = await c.env.DB.prepare(`
    UPDATE care_schedules
    SET enabled = 0,
        updated_at = ?,
        version = version + 1
    WHERE plantid = ?
      AND plantid IN (
        SELECT plantID
        FROM plants
        WHERE userid = ?
          AND deleted_at IS NULL
      )
    RETURNING *
  `)
    .bind(now, plantId, uid)
    .first<CareScheduleRow>()

  if (!schedule) {
    return c.json({
      error: {
        code: 'NOT_FOUND',
        message: 'Schedule not found',
      },
    }, 404)
  }

  return c.json(toScheduleResponse(schedule))
})

export default careSchedules