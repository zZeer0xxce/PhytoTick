import { Hono } from 'hono'
import {
  firebaseAuth,
  type FirebaseUser,
} from '../middleware/firebase-auth'
import { isRecord } from '../utils/validation'

type AppEnv = {
  Bindings: Env
  Variables: {
    firebaseUser: FirebaseUser
  }
}

type PlantRow = {
  plantID: string
  userid: string
  speciesid: string | null
  name: string
  notes: string | null
  photo_key: string | null
  added_at: string
  updated_at: string
  version: number
}

const plants = new Hono<AppEnv>()

// Проверка авторизации
plants.use('*', firebaseAuth)

// Создание профиля пользователя при первом обращении
plants.use('*', async (c, next) => {
  const { uid, email } = c.get('firebaseUser')

  if (!email) {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'Email is required',
      },
    }, 400)
  }

  const now = new Date().toISOString()
  const normalizedEmail = email.trim().toLowerCase()
  const displayName = normalizedEmail.split('@')[0].slice(0, 100)

  await c.env.DB.prepare(`
    INSERT INTO users (
      userID, email, display_name, created_at, updated_at
    )
    VALUES (?, ?, ?, ?, ?)
    ON CONFLICT(userID) DO UPDATE SET
      email = excluded.email,
      updated_at = excluded.updated_at
  `)
    .bind(uid, normalizedEmail, displayName, now, now)
    .run()

  await next()
})

// Преобразование записи БД в ответ API
function toPlantResponse(plant: PlantRow) {
  return {
    plantId: plant.plantID,
    speciesId: plant.speciesid,
    name: plant.name,
    notes: plant.notes,
    photoKey: plant.photo_key,
    addedAt: plant.added_at,
    updatedAt: plant.updated_at,
    version: plant.version,
  }
}

// GET — получение списка растений
plants.get('/', async (c) => {
  const { uid } = c.get('firebaseUser')

  const result = await c.env.DB.prepare(`
    SELECT *
    FROM plants
    WHERE userid = ?
      AND deleted_at IS NULL
    ORDER BY added_at DESC
  `)
    .bind(uid)
    .all<PlantRow>()

  return c.json({
    items: result.results.map(toPlantResponse),
  })
})

// GET — получение одного растения
plants.get('/:id', async (c) => {
  const { uid } = c.get('firebaseUser')
  const plantID = c.req.param('id')

  const plant = await c.env.DB.prepare(`
    SELECT *
    FROM plants
    WHERE plantID = ?
      AND userid = ?
      AND deleted_at IS NULL
  `)
    .bind(plantID, uid)
    .first<PlantRow>()

  if (!plant) {
    return c.json({
      error: {
        code: 'NOT_FOUND',
        message: 'Plant not found',
      },
    }, 404)
  }

  return c.json(toPlantResponse(plant))
})

// POST — добавление растения
plants.post('/', async (c) => {
  const { uid } = c.get('firebaseUser')

  const body: unknown = await c.req.json().catch(() => null)

  if (
    !isRecord(body) ||
    typeof body.name !== 'string' ||
    body.name.trim().length === 0 ||
    body.name.trim().length > 100
  ) {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'Invalid plant name',
      },
    }, 400)
  }

  const notesValue = body.notes

  if (
    notesValue !== undefined &&
    notesValue !== null &&
    (
      typeof notesValue !== 'string' ||
      notesValue.length > 2000
    )
  ) {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'Invalid plant notes',
      },
    }, 400)
  }

  const plantID = crypto.randomUUID()
  const now = new Date().toISOString()
  const name = body.name.trim()

  const notes =
    typeof notesValue === 'string'
      ? notesValue.trim() || null
      : null

  await c.env.DB.prepare(`
    INSERT INTO plants (
      plantID,
      userid,
      speciesid,
      name,
      notes,
      photo_key,
      added_at,
      updated_at,
      version
    )
    VALUES (?, ?, NULL, ?, ?, NULL, ?, ?, 1)
  `)
    .bind(plantID, uid, name, notes, now, now)
    .run()

  const plant = await c.env.DB.prepare(`
    SELECT *
    FROM plants
    WHERE plantID = ? AND userid = ?
  `)
    .bind(plantID, uid)
    .first<PlantRow>()

  if (!plant) {
    return c.json({
      error: {
        code: 'INTERNAL_ERROR',
        message: 'Failed to create plant',
      },
    }, 500)
  }

  return c.json(toPlantResponse(plant), 201)
})

// PATCH — редактирование растения
plants.patch('/:id', async (c) => {
  const { uid } = c.get('firebaseUser')
  const plantID = c.req.param('id')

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

  // Проверка и изменение названия
  if ('name' in body) {
    if (
      typeof body.name !== 'string' ||
      body.name.trim().length === 0 ||
      body.name.trim().length > 100
    ) {
      return c.json({
        error: {
          code: 'VALIDATION_ERROR',
          message: 'Invalid plant name',
        },
      }, 400)
    }

    updates.push('name = ?')
    values.push(body.name.trim())
  }

  // Проверка и изменение заметок
  if ('notes' in body) {
    if (
      body.notes !== null &&
      (
        typeof body.notes !== 'string' ||
        body.notes.length > 2000
      )
    ) {
      return c.json({
        error: {
          code: 'VALIDATION_ERROR',
          message: 'Invalid plant notes',
        },
      }, 400)
    }

    updates.push('notes = ?')

    values.push(
      typeof body.notes === 'string'
        ? body.notes.trim() || null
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

  const plant = await c.env.DB.prepare(`
    UPDATE plants
    SET ${updates.join(', ')},
        updated_at = ?,
        version = version + 1
    WHERE plantID = ?
      AND userid = ?
      AND deleted_at IS NULL
    RETURNING *
  `)
    .bind(...values, now, plantID, uid)
    .first<PlantRow>()

  if (!plant) {
    return c.json({
      error: {
        code: 'NOT_FOUND',
        message: 'Plant not found',
      },
    }, 404)
  }

  return c.json(toPlantResponse(plant))
})

// DELETE — мягкое удаление растения
plants.delete('/:id', async (c) => {
  const { uid } = c.get('firebaseUser')
  const plantID = c.req.param('id')

  const now = new Date().toISOString()

  const deleted = await c.env.DB.prepare(`
    UPDATE plants
    SET deleted_at = ?,
        updated_at = ?,
        version = version + 1
    WHERE plantID = ?
      AND userid = ?
      AND deleted_at IS NULL
    RETURNING plantID
  `)
    .bind(now, now, plantID, uid)
    .first<{ plantID: string }>()

  if (!deleted) {
    return c.json({
      error: {
        code: 'NOT_FOUND',
        message: 'Plant not found',
      },
    }, 404)
  }

  return c.body(null, 204)
})

export default plants