/**
 * Formats a backend `LocalDate` string (`YYYY-MM-DD`) for display, e.g. "3 Nov 2025".
 * Parsed as a local calendar date so the day never shifts across time zones.
 * Returns the input unchanged if it is not in the expected format.
 */
export function formatDate(isoDate: string): string {
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(isoDate);
  if (!match) return isoDate;
  const [, year, month, day] = match;
  return new Date(Number(year), Number(month) - 1, Number(day)).toLocaleDateString(undefined, {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  });
}
