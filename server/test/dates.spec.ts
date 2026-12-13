import { describe, it, expect } from 'vitest'
import { calculateNextDate } from '../src/utils/dates'

describe('calculateNextDate', () => {
  it('calculates next watering date', () => {
    expect(
      calculateNextDate('2026-12-12T10:00:00.000Z', 5)
    ).toBe('2026-12-17T10:00:00.000Z')
  })

  it('calculates next fertilizing date', () => {
    expect(
      calculateNextDate('2026-12-12T10:00:00.000Z', 21)
    ).toBe('2027-01-02T10:00:00.000Z')
  })

  it('handles month boundaries', () => {
    expect(
      calculateNextDate('2026-01-30T10:00:00.000Z', 5)
    ).toBe('2026-02-04T10:00:00.000Z')
  })

  it('handles leap years', () => {
    expect(
      calculateNextDate('2028-02-28T10:00:00.000Z', 1)
    ).toBe('2028-02-29T10:00:00.000Z')
  })
})