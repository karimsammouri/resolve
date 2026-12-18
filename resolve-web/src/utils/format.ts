export function formatDateTime(dateTime: string): string {
  return new Date(dateTime).toLocaleString()
}

export function formatEnum(value: string): string {
  return value.replaceAll('_', ' ')
}
