
import { Hono } from 'hono'
import {
  firebaseAuth,
  type FirebaseUser,
} from '../middleware/firebase-auth'

type AppEnv = {
  Bindings: Env
  Variables: {
    firebaseUser: FirebaseUser
  }
}

type PerenualPlant = {
  id: number
  common_name?: string | null
  scientific_name?: string[]
  description?: string | null
  watering?: string | null
  sunlight?: string[]
  cycle?: string | null
  care_level?: string | null
  indoor?: boolean | null
}

type PerenualListResponse = {
  data?: PerenualPlant[]
  last_page?: number
  current_page?: number
}

const species = new Hono<AppEnv>()

species.use('*', firebaseAuth)

function encodeCursor(q: string, page: number): string {
  return btoa(JSON.stringify({ q, page }))
    .replace(/\+/g, '-')
    .replace(/\//g, '_')
    .replace(/=+$/, '')
}

function decodeCursor(
  cursor: string,
  expectedQuery: string,
): number | null {
  try {
    const normalized = cursor
      .replace(/-/g, '+')
      .replace(/_/g, '/')

    const decoded = JSON.parse(atob(normalized)) as {
      q?: string
      page?: number
    }

    if (
      decoded.q !== expectedQuery ||
      !Number.isInteger(decoded.page) ||
      decoded.page! < 1
    ) {
      return null
    }

    return decoded.page!
  } catch {
    return null
  }
}

function mapSpecies(plant: PerenualPlant) {
  return {
    source: 'perenual',
    externalId: String(plant.id),
    scientificName:
      plant.scientific_name?.[0] ??
      plant.common_name ??
      `Plant ${plant.id}`,
    commonName: plant.common_name ?? null,
    description: plant.description ?? null,
    light: plant.sunlight?.join(', ') ?? null,
    watering: plant.watering ?? null,
    temperature: null,
    fetchedAt: new Date().toISOString(),
  }
}

async function saveSpecies(
  db: D1Database,
  plant: PerenualPlant,
) {
  const mapped = mapSpecies(plant)
  const existing = await db.prepare(`
    SELECT plantspeciesID
    FROM plant_species
    WHERE source = ? AND external_id = ?
  `)
    .bind(mapped.source, mapped.externalId)
    .first<{ plantspeciesID: string }>()

  const id = existing?.plantspeciesID ?? crypto.randomUUID()

  await db.prepare(`
    INSERT INTO plant_species (
      plantspeciesID,
      source,
      external_id,
      scientific_name,
      common_name,
      description,
      light,
      watering,
      temperature,
      fetched_at
    )
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    ON CONFLICT(source, external_id) DO UPDATE SET
      scientific_name = excluded.scientific_name,
      common_name = excluded.common_name,
      description = excluded.description,
      light = excluded.light,
      watering = excluded.watering,
      temperature = excluded.temperature,
      fetched_at = excluded.fetched_at
  `)
    .bind(
      id,
      mapped.source,
      mapped.externalId,
      mapped.scientificName,
      mapped.commonName,
      mapped.description,
      mapped.light,
      mapped.watering,
      mapped.temperature,
      mapped.fetchedAt,
    )
    .run()

  const saved = await db.prepare(`
    SELECT plantspeciesID
    FROM plant_species
    WHERE source = ? AND external_id = ?
  `)
    .bind(mapped.source, mapped.externalId)
    .first<{ plantspeciesID: string }>()

  return {
    speciesId: saved!.plantspeciesID,
    ...mapped,
  }
}

async function fetchPerenual(
  url: URL,
  apiKey: string,
): Promise<Response> {
  url.searchParams.set('key', apiKey)

  return fetch(url.toString(), {
    signal: AbortSignal.timeout(15000),
  })
}

// GET /api/v1/species/search?q=monstera&limit=20
species.get('/search', async (c) => {
  const apiKey = c.env.PERENUAL_API_KEY

  if (!apiKey) {
    return c.json({
      error: {
        code: 'SERVICE_UNAVAILABLE',
        message: 'Plant database is not configured',
      },
    }, 503)
  }

  const q = c.req.query('q')?.trim() ?? ''

  if (!q || q.length > 100) {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'Search query must contain 1-100 characters',
      },
    }, 400)
  }

  const limitValue = Number(c.req.query('limit') ?? '20')

  if (
    !Number.isInteger(limitValue) ||
    limitValue < 1 ||
    limitValue > 100
  ) {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'Limit must be between 1 and 100',
      },
    }, 400)
  }

  const cursor = c.req.query('cursor')
  const page = cursor
    ? decodeCursor(cursor, q)
    : 1

  if (page === null) {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'Invalid cursor for this search',
      },
    }, 400)
  }

  const url = new URL(
    'https://perenual.com/api/v2/species-list',
  )

  url.searchParams.set('q', q)
  url.searchParams.set('page', String(page))

  try {
    const response = await fetchPerenual(url, apiKey)

    if (response.status === 404) {
      return c.json({
        items: [],
        pagination: {
          limit: limitValue,
          nextCursor: null,
          hasMore: false,
        },
      })
    }

    if (!response.ok) {
      console.error('Perenual search error:', response.status)

      return c.json({
        error: {
          code: 'EXTERNAL_API_ERROR',
          message: 'Plant database request failed',
        },
      }, 502)
    }

    const result =
      await response.json() as PerenualListResponse

    if (!Array.isArray(result.data)) {
      return c.json({
        error: {
          code: 'EXTERNAL_API_ERROR',
          message: 'Invalid plant database response',
        },
      }, 502)
    }

    const plants = result.data.slice(0, limitValue)

    const items = await Promise.all(
      plants.map((plant) => saveSpecies(c.env.DB, plant)),
    )

    const hasMore =
      typeof result.last_page === 'number'
        ? page < result.last_page
        : false

    return c.json({
      items,
      pagination: {
        limit: limitValue,
        nextCursor: hasMore
          ? encodeCursor(q, page + 1)
          : null,
        hasMore,
      },
    })
  } catch (error) {
    const timeout =
      error instanceof Error &&
      (
        error.name === 'TimeoutError' ||
        error.name === 'AbortError'
      )

    return c.json({
      error: {
        code: timeout
          ? 'EXTERNAL_API_TIMEOUT'
          : 'EXTERNAL_API_ERROR',
        message: timeout
          ? 'Plant database request timed out'
          : 'Unable to contact plant database',
      },
    }, timeout ? 504 : 502)
  }
})

// GET /api/v1/species/:id


species.get('/:id', async (c) => {
  const speciesId = c.req.param('id')
  const apiKey = c.env.PERENUAL_API_KEY

  if (
    !/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(speciesId)
  ) {
    return c.json({
      error: { code: 'VALIDATION_ERROR', message: 'Invalid species ID' },
    }, 400)
  }

  const plant = await c.env.DB.prepare(`
    SELECT *
    FROM plant_species
    WHERE plantspeciesID = ?
    LIMIT 1
  `)
    .bind(speciesId)
    .first<{
      plantspeciesID: string
      source: string
      external_id: string
      scientific_name: string
      common_name: string | null
      description: string | null
      light: string | null
      watering: string | null
      temperature: string | null
      fetched_at: string
    }>()

  if (!plant) {
    return c.json({
      error: { code: 'NOT_FOUND', message: 'Plant species not found' },
    }, 404)
  }

  const cachedResponse = () => ({
    speciesId: plant.plantspeciesID,
    source: plant.source,
    externalId: plant.external_id,
    scientificName: plant.scientific_name,
    commonName: plant.common_name,
    description: plant.description,
    light: plant.light,
    watering: plant.watering,
    temperature: plant.temperature,
    fetchedAt: plant.fetched_at,
  })

  if (!apiKey) {
    return c.json(cachedResponse())
  }

  try {
    const url = new URL(
      `https://perenual.com/api/v2/species/details/${plant.external_id}`,
    )

    const response = await fetchPerenual(url, apiKey)

    if (response.status === 429) {
      console.warn('Perenual rate limit reached; using D1 cache')
      return c.json(cachedResponse())
    }

    if (response.status === 404) {
      return c.json(cachedResponse())
    }

    if (!response.ok) {
      console.error('Perenual details error:', response.status)
      return c.json(cachedResponse())
    }

    const details = await response.json() as PerenualPlant

    if (
      typeof details.id !== 'number' ||
      String(details.id) !== plant.external_id
    ) {
      return c.json(cachedResponse())
    }

    const saved = await saveSpecies(c.env.DB, details)

    return c.json(saved)
  } catch (error) {
    console.error('Perenual details request failed')
    return c.json(cachedResponse())
  }
})




export default species
