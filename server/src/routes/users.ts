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

type UserRow = {
  userID: string
  email: string
  display_name: string
  created_at: string
  updated_at: string
}

const users = new Hono<AppEnv>()

// Защита всех маршрутов профиля
users.use('*', firebaseAuth)

// Преобразование записи БД в JSON-модель API
function toUserResponse(user: UserRow) {
  return {
    userId: user.userID,
    email: user.email,
    displayName: user.display_name,
    createdAt: user.created_at,
    updatedAt: user.updated_at,
  }
}

// Получение или первоначальное создание профиля
users.get('/me', async (c) => {
  const { uid, email } = c.get('firebaseUser')

  if (!email) {
    return c.json(
      {
        error: {
          code: 'VALIDATION_ERROR',
          message: 'Email is required',
        },
      },
      400,
    )
  }

  const now = new Date().toISOString()
  const normalizedEmail = email.trim().toLowerCase()
  const displayName = normalizedEmail.split('@')[0].slice(0, 100)

  await c.env.DB.prepare(`
    INSERT INTO users (
      userID,
      email,
      display_name,
      created_at,
      updated_at
    )
    VALUES (?, ?, ?, ?, ?)
    ON CONFLICT(userID) DO NOTHING
  `)
    .bind(uid, normalizedEmail, displayName, now, now)
    .run()

  const user = await c.env.DB.prepare(`
    SELECT *
    FROM users
    WHERE userID = ?
  `)
    .bind(uid)
    .first<UserRow>()

  if (!user) {
    return c.json(
      {
        error: {
          code: 'NOT_FOUND',
          message: 'User not found',
        },
      },
      404,
    )
  }

  return c.json(toUserResponse(user))
})

// Изменение имени пользователя
users.patch('/me', async (c) => {
  const { uid } = c.get('firebaseUser')

  const body: unknown = await c.req.json().catch(() => null)

  if (
    !isRecord(body) ||
    typeof body.displayName !== 'string' ||
    body.displayName.trim().length === 0 ||
    body.displayName.trim().length > 100
  ) {
    return c.json(
      {
        error: {
          code: 'VALIDATION_ERROR',
          message: 'Invalid display name',
        },
      },
      400,
    )
  }

  const user = await c.env.DB.prepare(`
    UPDATE users
    SET display_name = ?,
        updated_at = ?
    WHERE userID = ?
    RETURNING *
  `)
    .bind(
      body.displayName.trim(),
      new Date().toISOString(),
      uid,
    )
    .first<UserRow>()

  if (!user) {
    return c.json(
      {
        error: {
          code: 'NOT_FOUND',
          message: 'User not found',
        },
      },
      404,
    )
  }

  return c.json(toUserResponse(user))
})

export default users