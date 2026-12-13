
import { Hono } from 'hono'
import { env } from 'cloudflare:test'
import {
  beforeAll,
  beforeEach,
  describe,
  expect,
  it,
  vi,
} from 'vitest'

// Подменяем Firebase только в этом тестовом файле.
// Это позволяет проверять бизнес-логику маршрутов.
vi.mock('../src/middleware/firebase-auth', () => ({
  firebaseAuth: async (c: any, next: any) => {
    const uid = c.req.header('x-test-uid') || 'test-user'
    const emailHeader = c.req.header('x-test-email')

    const email =
      emailHeader === '__missing__'
        ? undefined
        : emailHeader ?? `${uid}@example.com`

    c.set('firebaseUser', {
      uid,
      ...(email ? { email } : {}),
    })

    await next()
  },
}))

import users from '../src/routes/users'
import plants from '../src/routes/plants'
import careRecords from '../src/routes/care-records'
import careSchedules from '../src/routes/care-schedules'

type TestEnv = {
  Bindings: Env
  Variables: {
    firebaseUser: {
      uid: string
      email?: string
    }
  }
}

const TEST_UID = 'test-user'
const OTHER_UID = 'other-user'

const app = new Hono<TestEnv>()

app.route('/api/v1/users', users)
app.route('/api/v1/plants', plants)
app.route('/api/v1', careRecords)
app.route('/api/v1', careSchedules)

// Создание таблиц для тестовой базы
async function createTestSchema() {
  const statements = [
    `CREATE TABLE IF NOT EXISTS users (
      userID TEXT PRIMARY KEY NOT NULL,
      email TEXT NOT NULL UNIQUE,
      display_name TEXT NOT NULL,
      created_at TEXT NOT NULL,
      updated_at TEXT NOT NULL
    )`,

    `CREATE TABLE IF NOT EXISTS plant_species (
      plantspeciesID TEXT PRIMARY KEY NOT NULL,
      source TEXT NOT NULL,
      external_id TEXT NOT NULL,
      scientific_name TEXT NOT NULL,
      common_name TEXT,
      description TEXT,
      light TEXT,
      watering TEXT,
      temperature TEXT,
      fetched_at TEXT,
      UNIQUE(source, external_id)
    )`,

    `CREATE TABLE IF NOT EXISTS plants (
      plantID TEXT PRIMARY KEY NOT NULL,
      userid TEXT NOT NULL,
      speciesid TEXT,
      name TEXT NOT NULL,
      notes TEXT,
      photo_key TEXT,
      added_at TEXT NOT NULL,
      updated_at TEXT NOT NULL,
      deleted_at TEXT,
      version INTEGER NOT NULL DEFAULT 1,
      FOREIGN KEY (userid) REFERENCES users(userID),
      FOREIGN KEY (speciesid)
        REFERENCES plant_species(plantspeciesID)
    )`,

    `CREATE TABLE IF NOT EXISTS care_schedules (
      carescheduleID TEXT PRIMARY KEY NOT NULL,
      plantid TEXT NOT NULL UNIQUE,
      watering_interval_days INTEGER,
      fertilizing_interval_days INTEGER,
      next_watering_at TEXT,
      next_fertilizing_at TEXT,
      enabled INTEGER NOT NULL DEFAULT 1,
      created_at TEXT NOT NULL,
      updated_at TEXT NOT NULL,
      version INTEGER NOT NULL DEFAULT 1,
      FOREIGN KEY (plantid) REFERENCES plants(plantID)
    )`,

    `CREATE TABLE IF NOT EXISTS care_records (
      carerecordID TEXT PRIMARY KEY NOT NULL,
      plantid TEXT NOT NULL,
      type TEXT NOT NULL,
      occurred_at TEXT NOT NULL,
      note TEXT,
      created_at TEXT NOT NULL,
      updated_at TEXT NOT NULL,
      deleted_at TEXT,
      version INTEGER NOT NULL DEFAULT 1,
      FOREIGN KEY (plantid) REFERENCES plants(plantID)
    )`,
  ]

  for (const statement of statements) {
    await env.DB.prepare(statement).run()
  }
}

// Создание тестового пользователя
async function seedUser(
  uid: string,
  email: string,
) {
  const now = new Date().toISOString()

  await env.DB.prepare(`
    INSERT INTO users (
      userID,
      email,
      display_name,
      created_at,
      updated_at
    )
    VALUES (?, ?, ?, ?, ?)
  `)
    .bind(uid, email, uid, now, now)
    .run()
}

// Создание тестового растения
async function seedPlant(
  plantId: string,
  ownerId = TEST_UID,
) {
  const now = new Date().toISOString()

  await env.DB.prepare(`
    INSERT INTO plants (
      plantID,
      userid,
      speciesid,
      name,
      notes,
      photo_key,
      added_at,
      updated_at,
      deleted_at,
      version
    )
    VALUES (?, ?, NULL, ?, NULL, NULL, ?, ?, NULL, 1)
  `)
    .bind(
      plantId,
      ownerId,
      'Test Monstera',
      now,
      now,
    )
    .run()
}

// Создание тестовой записи ухода
async function seedCareRecord(
  recordId: string,
  plantId: string,
) {
  const now = new Date().toISOString()

  await env.DB.prepare(`
    INSERT INTO care_records (
      carerecordID,
      plantid,
      type,
      occurred_at,
      note,
      created_at,
      updated_at,
      deleted_at,
      version
    )
    VALUES (?, ?, 'watering', ?, NULL, ?, ?, NULL, 1)
  `)
    .bind(recordId, plantId, now, now, now)
    .run()
}

// Универсальная функция HTTP-запроса
async function apiRequest(
  path: string,
  method = 'GET',
  body?: unknown,
  extraHeaders: Record<string, string> = {},
) {
  const headers: Record<string, string> = {
    'x-test-uid': TEST_UID,
    ...extraHeaders,
  }

  if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
  }

  const init: RequestInit = {
    method,
    headers,
  }

  if (body !== undefined) {
    init.body = JSON.stringify(body)
  }

  return app.request(
    `http://localhost${path}`,
    init,
    env,
  )
}

// Подготовка тестовой базы
beforeAll(async () => {
  await createTestSchema()
})

// Очистка базы перед каждым тестом
beforeEach(async () => {
  await env.DB.prepare('DELETE FROM care_records').run()
  await env.DB.prepare('DELETE FROM care_schedules').run()
  await env.DB.prepare('DELETE FROM plants').run()
  await env.DB.prepare('DELETE FROM users').run()

  await seedUser(TEST_UID, 'test@example.com')
  await seedUser(OTHER_UID, 'other@example.com')
})

// ==========================================
// USERS
// ==========================================

describe('Users API — negative tests', () => {
  it('rejects profile request without email', async () => {
    const response = await apiRequest(
      '/api/v1/users/me',
      'GET',
      undefined,
      {
        'x-test-email': '__missing__',
      },
    )

    expect(response.status).toBe(400)
  })

  it('rejects empty display name', async () => {
    const response = await apiRequest(
      '/api/v1/users/me',
      'PATCH',
      {
        displayName: '   ',
      },
    )

    expect(response.status).toBe(400)
  })

  it('rejects display name longer than 100 characters', async () => {
    const response = await apiRequest(
      '/api/v1/users/me',
      'PATCH',
      {
        displayName: 'A'.repeat(101),
      },
    )

    expect(response.status).toBe(400)
  })

  it('returns 404 for missing user profile', async () => {
    const response = await apiRequest(
      '/api/v1/users/me',
      'PATCH',
      {
        displayName: 'Test User',
      },
      {
        'x-test-uid': 'missing-user',
      },
    )

    expect(response.status).toBe(404)
  })
})

// ==========================================
// PLANTS
// ==========================================

describe('Plants API — negative tests', () => {
  it('rejects plant without name', async () => {
    const response = await apiRequest(
      '/api/v1/plants',
      'POST',
      {},
    )

    expect(response.status).toBe(400)
  })

  it('rejects empty plant name', async () => {
    const response = await apiRequest(
      '/api/v1/plants',
      'POST',
      {
        name: '   ',
      },
    )

    expect(response.status).toBe(400)
  })

  it('rejects plant name longer than 100 characters', async () => {
    const response = await apiRequest(
      '/api/v1/plants',
      'POST',
      {
        name: 'A'.repeat(101),
      },
    )

    expect(response.status).toBe(400)
  })

  it('rejects invalid notes type', async () => {
    const response = await apiRequest(
      '/api/v1/plants',
      'POST',
      {
        name: 'Monstera',
        notes: 123,
      },
    )

    expect(response.status).toBe(400)
  })

  it('returns 404 for missing plant', async () => {
    const response = await apiRequest(
      '/api/v1/plants/missing-plant',
    )

    expect(response.status).toBe(404)
  })

  it('does not expose another user plant', async () => {
    await seedPlant('foreign-plant', OTHER_UID)

    const response = await apiRequest(
      '/api/v1/plants/foreign-plant',
    )

    expect(response.status).toBe(404)
  })

  it('does not include another user plants in list', async () => {
    await seedPlant('foreign-plant', OTHER_UID)

    const response = await apiRequest('/api/v1/plants')

    expect(response.status).toBe(200)

    const body = await response.json() as {
      items: Array<{ plantId: string }>
    }

    expect(body.items).toHaveLength(0)
  })

  it('rejects empty plant update', async () => {
    await seedPlant('test-plant')

    const response = await apiRequest(
      '/api/v1/plants/test-plant',
      'PATCH',
      {},
    )

    expect(response.status).toBe(400)
  })

  it('returns 404 when updating missing plant', async () => {
    const response = await apiRequest(
      '/api/v1/plants/missing-plant',
      'PATCH',
      {
        name: 'New name',
      },
    )

    expect(response.status).toBe(404)
  })

  it('returns 404 when deleting missing plant', async () => {
    const response = await apiRequest(
      '/api/v1/plants/missing-plant',
      'DELETE',
    )

    expect(response.status).toBe(404)
  })
})

// ==========================================
// CARE RECORDS
// ==========================================

describe('Care Records API — negative tests', () => {
  it('returns 404 for missing plant history', async () => {
    const response = await apiRequest(
      '/api/v1/plants/missing-plant/care-records',
    )

    expect(response.status).toBe(404)
  })

  it('does not expose another user care history', async () => {
    await seedPlant('foreign-plant', OTHER_UID)

    const response = await apiRequest(
      '/api/v1/plants/foreign-plant/care-records',
    )

    expect(response.status).toBe(404)
  })

  it('rejects invalid care record type', async () => {
    const response = await apiRequest(
      '/api/v1/plants/test-plant/care-records',
      'POST',
      {
        type: 'invalid-type',
        occurredAt: new Date().toISOString(),
      },
    )

    expect(response.status).toBe(400)
  })

  it('rejects invalid care record date', async () => {
    const response = await apiRequest(
      '/api/v1/plants/test-plant/care-records',
      'POST',
      {
        type: 'watering',
        occurredAt: 'not-a-date',
      },
    )

    expect(response.status).toBe(400)
  })

  it('rejects invalid care record note', async () => {
    await seedPlant('test-plant')

    const response = await apiRequest(
      '/api/v1/plants/test-plant/care-records',
      'POST',
      {
        type: 'watering',
        occurredAt: new Date().toISOString(),
        note: 123,
      },
    )

    expect(response.status).toBe(400)
  })

  it('returns 404 when creating record for missing plant', async () => {
    const response = await apiRequest(
      '/api/v1/plants/missing-plant/care-records',
      'POST',
      {
        type: 'watering',
        occurredAt: new Date().toISOString(),
      },
    )

    expect(response.status).toBe(404)
  })

  it('rejects invalid care record update type', async () => {
    const response = await apiRequest(
      '/api/v1/care-records/missing-record',
      'PATCH',
      {
        type: 'invalid-type',
      },
    )

    expect(response.status).toBe(400)
  })

  it('returns 404 when updating missing care record', async () => {
    const response = await apiRequest(
      '/api/v1/care-records/missing-record',
      'PATCH',
      {
        type: 'watering',
      },
    )

    expect(response.status).toBe(404)
  })

  it('returns 404 when deleting missing care record', async () => {
    const response = await apiRequest(
      '/api/v1/care-records/missing-record',
      'DELETE',
    )

    expect(response.status).toBe(404)
  })

  it('does not allow updating another user care record', async () => {
    await seedPlant('foreign-plant', OTHER_UID)
    await seedCareRecord('foreign-record', 'foreign-plant')

    const response = await apiRequest(
      '/api/v1/care-records/foreign-record',
      'PATCH',
      {
        type: 'pruning',
      },
    )

    expect(response.status).toBe(404)
  })
})

// ==========================================
// CARE SCHEDULES
// ==========================================

describe('Care Schedules API — negative tests', () => {
  it('returns 404 for missing plant schedule', async () => {
    const response = await apiRequest(
      '/api/v1/plants/missing-plant/schedule',
    )

    expect(response.status).toBe(404)
  })

  it('does not expose another user schedule', async () => {
    await seedPlant('foreign-plant', OTHER_UID)

    const response = await apiRequest(
      '/api/v1/plants/foreign-plant/schedule',
    )

    expect(response.status).toBe(404)
  })

  it('rejects zero watering interval', async () => {
    await seedPlant('test-plant')

    const response = await apiRequest(
      '/api/v1/plants/test-plant/schedule',
      'PUT',
      {
        wateringIntervalDays: 0,
        fertilizingIntervalDays: 14,
      },
    )

    expect(response.status).toBe(400)
  })

  it('rejects negative interval', async () => {
    await seedPlant('test-plant')

    const response = await apiRequest(
      '/api/v1/plants/test-plant/schedule',
      'PUT',
      {
        wateringIntervalDays: -5,
        fertilizingIntervalDays: 14,
      },
    )

    expect(response.status).toBe(400)
  })

  it('rejects interval above 365 days', async () => {
    await seedPlant('test-plant')

    const response = await apiRequest(
      '/api/v1/plants/test-plant/schedule',
      'PUT',
      {
        wateringIntervalDays: 366,
        fertilizingIntervalDays: 14,
      },
    )

    expect(response.status).toBe(400)
  })

  it('rejects schedule with both intervals null', async () => {
    await seedPlant('test-plant')

    const response = await apiRequest(
      '/api/v1/plants/test-plant/schedule',
      'PUT',
      {
        wateringIntervalDays: null,
        fertilizingIntervalDays: null,
      },
    )

    expect(response.status).toBe(400)
  })

  it('rejects non-boolean enabled value', async () => {
    await seedPlant('test-plant')

    const response = await apiRequest(
      '/api/v1/plants/test-plant/schedule',
      'PUT',
      {
        wateringIntervalDays: 5,
        fertilizingIntervalDays: 14,
        enabled: 'yes',
      },
    )

    expect(response.status).toBe(400)
  })

  it('returns 404 when creating schedule for missing plant', async () => {
    const response = await apiRequest(
      '/api/v1/plants/missing-plant/schedule',
      'PUT',
      {
        wateringIntervalDays: 5,
        fertilizingIntervalDays: 14,
      },
    )

    expect(response.status).toBe(404)
  })

  it('returns 404 when deleting missing schedule', async () => {
    await seedPlant('test-plant')

    const response = await apiRequest(
      '/api/v1/plants/test-plant/schedule',
      'DELETE',
    )

    expect(response.status).toBe(404)
  })
})
