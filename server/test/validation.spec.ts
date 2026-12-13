import { describe, it, expect } from 'vitest'
import {
  isRecord,
  isValidInterval,
} from '../src/utils/validation'

describe('isRecord', () => {
  it('accepts objects', () => {
    expect(isRecord({ name: 'Monstera' })).toBe(true)
  })

  it('rejects null', () => {
    expect(isRecord(null)).toBe(false)
  })

  it('rejects arrays', () => {
    expect(isRecord([])).toBe(false)
  })

  it('rejects strings', () => {
    expect(isRecord('Monstera')).toBe(false)
  })
})

describe('isValidInterval', () => {
  it('accepts a valid interval', () => {
    expect(isValidInterval(5)).toBe(true)
    expect(isValidInterval(1)).toBe(true)
    expect(isValidInterval(365)).toBe(true)
  })

  it('accepts null', () => {
    expect(isValidInterval(null)).toBe(true)
  })

  it('rejects zero', () => {
    expect(isValidInterval(0)).toBe(false)
  })

  it('rejects negative numbers', () => {
    expect(isValidInterval(-5)).toBe(false)
  })

  it('rejects fractional numbers', () => {
    expect(isValidInterval(2.5)).toBe(false)
  })

  it('rejects intervals above 365 days', () => {
    expect(isValidInterval(366)).toBe(false)
  })

  it('rejects strings', () => {
    expect(isValidInterval('5')).toBe(false)
  })
})