// Macht aus Sekunden die übliche Schreibweise ohne Einheit, zum Beispiel 405 zu "6:45".
export function formatTime(seconds: number): string {
  const minutes = Math.floor(seconds / 60)
  const rest = String(seconds % 60).padStart(2, '0')
  return `${minutes}:${rest}`
}
