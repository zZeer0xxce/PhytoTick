
import { createMiddleware } from 'hono/factory'
import { createRemoteJWKSet, jwtVerify } from 'jose'

// Данные авторизованного пользователя
export type FirebaseUser = {
  uid: string
  email?: string
}

// Типы окружения Hono
type AuthEnv = {
  Bindings: Env
  Variables: {
    firebaseUser: FirebaseUser
  }
}

// Публичные ключи Firebase
const firebaseJwks = createRemoteJWKSet(
  new URL(
    'https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com',
  ),
)

// Middleware проверки авторизации и ограничения запросов
export const firebaseAuth = createMiddleware<AuthEnv>(
  async (c, next) => {
    const authHeader = c.req.header('Authorization')

    // Проверяем наличие Bearer Token
    const match = authHeader?.match(/^Bearer\s+(.+)$/i)

    if (!match) {
      return c.json(
        {
          error: {
            code: 'UNAUTHORIZED',
            message: 'Authentication required',
          },
        },
        401,
      )
    }

    const token = match[1].trim()
    const projectId = c.env.FIREBASE_PROJECT_ID

    if (!projectId) {
      return c.json(
        {
          error: {
            code: 'INTERNAL_ERROR',
            message: 'Firebase configuration is missing',
          },
        },
        500,
      )
    }

    try {
      // Проверяем подпись и claims токена
      const { payload } = await jwtVerify(token, firebaseJwks, {
        issuer: `https://securetoken.google.com/${projectId}`,
        audience: projectId,
        algorithms: ['RS256'],
        requiredClaims: ['exp', 'iat', 'sub', 'auth_time'],
      })

      const now = Math.floor(Date.now() / 1000)

      // Проверяем обязательные данные Firebase
      if (
        typeof payload.sub !== 'string' ||
        payload.sub.length === 0 ||
        typeof payload.iat !== 'number' ||
        payload.iat > now ||
        typeof payload.auth_time !== 'number' ||
        payload.auth_time > now
      ) {
        throw new Error('Invalid Firebase token claims')
      }

      // Сохраняем пользователя в контексте Hono
      c.set('firebaseUser', {
        uid: payload.sub,
        ...(typeof payload.email === 'string'
          ? { email: payload.email }
          : {}),
      })
    } catch {
      return c.json(
        {
          error: {
            code: 'INVALID_TOKEN',
            message: 'Invalid or expired Firebase ID token',
          },
        },
        401,
      )
    }

    // Ограничиваем количество запросов пользователя
    const user = c.get('firebaseUser')

    const { success } = await c.env.API_RATE_LIMITER.limit({
      key: user.uid,
    })

    if (!success) {
      return c.json(
        {
          error: {
            code: 'RATE_LIMIT_EXCEEDED',
            message: 'Too many requests. Please try again later.',
          },
        },
        429,
      )
    }

    // Передаём управление следующему обработчику
    await next()
  },
)
