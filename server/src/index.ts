
import { Hono } from 'hono'
import {
  firebaseAuth,
  type FirebaseUser,
} from './middleware/firebase-auth'

import users from './routes/users'
import plants from './routes/plants'
import careRecords from './routes/care-records'
import careSchedules from './routes/care-schedules'
import identification from './routes/identification'
import species from './routes/species'

type AppEnv = {
  Bindings: Env
  Variables: {
    firebaseUser: FirebaseUser
  }
}

const app = new Hono<AppEnv>()

// Логирование HTTP-запросов
app.use('*', async (c, next) => {
  const startedAt = Date.now()

  await next()

  console.log(
    JSON.stringify({
      level: 'info',
      event: 'http_request',
      method: c.req.method,
      path: c.req.path,
      status: c.res.status,
      durationMs: Date.now() - startedAt,
      timestamp: new Date().toISOString(),
    }),
  )
})

// Проверка доступности сервера
app.get('/health', (c) => {
  return c.json({
    status: 'ok',
    service: 'phytotick-api',
    version: '0.1.0',
  })
})

// Проверка авторизации
app.get('/api/v1/auth/verify', firebaseAuth, (c) => {
  const user = c.get('firebaseUser')

  return c.json({
    status: 'authenticated',
    user: {
      uid: user.uid,
      email: user.email ?? null,
    },
  })
})

// Маршруты профиля пользователя
app.route('/api/v1/users', users)

// Маршруты растений
app.route('/api/v1/plants', plants)

// Маршруты истории ухода
app.route('/api/v1', careRecords)

// Маршруты расписания ухода
app.route('/api/v1', careSchedules)

// Распознавание растений через Pl@ntNet
app.route('/api/v1/identify', identification)

// Справочник растений через Perenual
app.route('/api/v1/species', species)

// Обработка неизвестных маршрутов
app.notFound((c) => {
  return c.json(
    {
      error: {
        code: 'NOT_FOUND',
        message: 'Route not found',
      },
    },
    404,
  )
})

// Обработка внутренних ошибок сервера
app.onError((error, c) => {
  console.error(
    JSON.stringify({
      level: 'error',
      event: 'unhandled_error',
      method: c.req.method,
      path: c.req.path,
      message: error.message,
      timestamp: new Date().toISOString(),
    }),
  )

  return c.json(
    {
      error: {
        code: 'INTERNAL_ERROR',
        message: 'Internal server error',
      },
    },
    500,
  )
})

export default app
