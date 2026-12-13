export function isRecord(
  value: unknown,
): value is Record<string, unknown> {
  return (
    typeof value === 'object' &&
    value !== null &&
    !Array.isArray(value)
  )
}

export function isValidInterval(
  value: unknown,
): value is number | null {
  return (
    value === null ||
    (
      typeof value === 'number' &&
      Number.isInteger(value) &&
      value >= 1 &&
      value <= 365
    )
  )
}