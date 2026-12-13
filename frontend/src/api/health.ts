// Aufbau der Antwort von GET /api/health, so wie das Backend sie liefert.
export type HealthResponse = {
  status: string
  service: string
}

// Fragt das Backend, ob es läuft. Bei einem Fehlerstatus wird ein Fehler geworfen.
export async function fetchHealth(): Promise<HealthResponse> {
  const response = await fetch('/api/health')
  if (!response.ok) {
    throw new Error(`Backend antwortet mit Status ${response.status}`)
  }
  return response.json()
}
