
import { SELF } from 'cloudflare:test'
import { describe, it, expect } from 'vitest'

describe('PhytoTick API', () => {

  // Тест 1. Доступность сервера
  it('returns 200 for health check', async () => {
    const response = await SELF.fetch(
      'http://example.com/health'
    )

    expect(response.status).toBe(200)
  })

  // Тест 2. Статус сервиса
  it('returns correct service status', async () => {
    const response = await SELF.fetch(
      'http://example.com/health'
    )

    const body = await response.json()

    expect(body).toMatchObject({
      status: 'ok',
      service: 'phytotick-api',
      version: '0.1.0',
    })
  })

  // Тест 3. Несуществующий маршрут
  it('returns 404 for unknown route', async () => {
    const response = await SELF.fetch(
      'http://example.com/unknown'
    )

    expect(response.status).toBe(404)

    expect(await response.json()).toMatchObject({
      error: {
        code: 'NOT_FOUND',
        message: 'Route not found',
      },
    })
  })

  // Тест 4. Отсутствие токена
  it('rejects requests without token', async () => {
    const response = await SELF.fetch(
      'http://example.com/api/v1/auth/verify'
    )

    expect(response.status).toBe(401)

    expect(await response.json()).toMatchObject({
      error: {
        code: 'UNAUTHORIZED',
      },
    })
  })

  // Тест 5. Недействительный токен
  it('rejects invalid Firebase token', async () => {
    const response = await SELF.fetch(
      'http://example.com/api/v1/auth/verify',
      {
        headers: {
          Authorization: 'Bearer invalid-token',
        },
      },
    )

    expect(response.status).toBe(401)

    expect(await response.json()).toMatchObject({
      error: {
        code: 'INVALID_TOKEN',
      },
    })
  })
})
