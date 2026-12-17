
import { Hono } from 'hono'
import { firebaseAuth, type FirebaseUser } from '../middleware/firebase-auth'

type AppEnv = {
  Bindings: Env
  Variables: {
    firebaseUser: FirebaseUser
  }
}

type PlantNetResult = {
  score?: number
  species?: {
    scientificNameWithoutAuthor?: string
    commonNames?: string[]
  }
}

type PlantNetResponse = {
  results?: PlantNetResult[]
}

const identification = new Hono<AppEnv>()

// Все запросы требуют Firebase-авторизации.
identification.use('*', firebaseAuth)

// POST /api/v1/identify
identification.post('/', async (c) => {
  const apiKey = c.env.PLANTNET_API_KEY

  if (!apiKey) {
    return c.json({
      error: {
        code: 'SERVICE_UNAVAILABLE',
        message: 'Plant identification is not configured',
      },
    }, 503)
  }

  // Получаем multipart/form-data.
  const body = await c.req.parseBody().catch(() => null)

  if (!body || !('photo' in body)) {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'Photo is required',
      },
    }, 400)
  }

  const photo = body.photo

  if (!(photo instanceof File)) {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'Invalid photo',
      },
    }, 400)
  }

  // Ограничиваем размер фотографии 5 МиБ.
  const MAX_FILE_SIZE = 5 * 1024 * 1024

  if (photo.size === 0) {
    return c.json({
      error: {
        code: 'VALIDATION_ERROR',
        message: 'Photo is empty',
      },
    }, 400)
  }

  if (photo.size > MAX_FILE_SIZE) {
    return c.json({
      error: {
        code: 'FILE_TOO_LARGE',
        message: 'Photo must not exceed 5 MiB',
      },
    }, 413)
  }

  // Pl@ntNet принимает JPEG и PNG.
  if (
    photo.type !== 'image/jpeg' &&
    photo.type !== 'image/png'
  ) {
    return c.json({
      error: {
        code: 'UNSUPPORTED_MEDIA_TYPE',
        message: 'Only JPEG and PNG are supported',
      },
    }, 415)
  }

  // Формируем запрос для Pl@ntNet.
  const formData = new FormData()

  formData.append('images', photo, photo.name || 'plant.jpg')
  formData.append('organs', 'auto')

  const url = new URL(
    'https://my-api.plantnet.org/v2/identify/all',
  )

  url.searchParams.set('api-key', apiKey)
  url.searchParams.set('nb-results', '5')
  url.searchParams.set('lang', 'en')

  try {
    const response = await fetch(url.toString(), {
      method: 'POST',
      body: formData,
      signal: AbortSignal.timeout(25000),
    })

    // Pl@ntNet не нашёл растение.
    if (response.status === 404) {
      return c.json({
        candidates: [],
      })
    }

    if (!response.ok) {
      console.error('PlantNet API error:', {
        status: response.status,
      })

      return c.json({
        error: {
          code: 'EXTERNAL_API_ERROR',
          message: 'Plant identification service failed',
        },
      }, 502)
    }

    const result = await response.json() as PlantNetResponse

    if (!Array.isArray(result.results)) {
      return c.json({
        error: {
          code: 'EXTERNAL_API_ERROR',
          message: 'Invalid identification response',
        },
      }, 502)
    }

    // Приводим ответ к формату нашего OpenAPI.
    const candidates = result.results
      .filter((item) => {
        return typeof item.species?.scientificNameWithoutAuthor === 'string'
      })
      .map((item) => ({
        scientificName:
          item.species!.scientificNameWithoutAuthor!,
        commonName:
          item.species!.commonNames?.[0] ?? null,
        probability:
          typeof item.score === 'number'
            ? Math.max(0, Math.min(1, item.score))
            : null,
      }))

    return c.json({
      candidates,
    })
  } catch (error) {
    const isTimeout =
      error instanceof Error &&
      (
        error.name === 'TimeoutError' ||
        error.name === 'AbortError'
      )

    if (isTimeout) {
      return c.json({
        error: {
          code: 'EXTERNAL_API_TIMEOUT',
          message: 'Plant identification timed out',
        },
      }, 504)
    }

    console.error('PlantNet request failed')

    return c.json({
      error: {
        code: 'EXTERNAL_API_ERROR',
        message: 'Unable to contact plant identification service',
      },
    }, 502)
  }
})

export default identification
