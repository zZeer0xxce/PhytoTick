export function calculateNextDate(
  occurredAt: string,
  intervalDays: number,
): string {
  const millisecondsPerDay = 24 * 60 * 60 * 1000

  return new Date(
    Date.parse(occurredAt) +
    intervalDays * millisecondsPerDay,
  ).toISOString()
}