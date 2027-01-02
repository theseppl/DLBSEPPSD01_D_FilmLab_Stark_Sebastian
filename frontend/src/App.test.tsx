import { render, screen } from '@testing-library/react'
import { afterEach, describe, expect, it, vi } from 'vitest'
import App from './App'

describe('App', () => {
  // Stellt nach jedem Test das echte fetch wieder her.
  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('zeigt den Status an, wenn das Backend antwortet', async () => {
    // Ersetzt fetch durch eine Attrappe. Sie antwortet je nach Adresse mit Status oder Rezeptliste.
    vi.stubGlobal(
      'fetch',
      vi.fn(async (url: string) => ({
        ok: true,
        json: async () =>
          url === '/api/health' ? { status: 'ok', service: 'filmlab-backend' } : [],
      })),
    )

    render(<App />)

    // findByText wartet, bis die Antwort angekommen und angezeigt ist.
    expect(await screen.findByText(/Backend erreichbar/)).toBeInTheDocument()
    expect(screen.getByText(/filmlab-backend/)).toBeInTheDocument()
  })

  it('zeigt eine Fehlermeldung, wenn das Backend nicht erreichbar ist', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new Error('offline')))

    render(<App />)

    expect(await screen.findByText('Backend nicht erreichbar')).toBeInTheDocument()
  })

  it('zeigt eine Fehlermeldung bei einem Fehlerstatus des Backends', async () => {
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({ ok: false, status: 500 }))

    render(<App />)

    expect(await screen.findByText('Backend nicht erreichbar')).toBeInTheDocument()
  })

  it('zeigt auch die Rezeptliste an', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (url: string) => ({
        ok: true,
        json: async () =>
          url === '/api/health'
            ? { status: 'ok', service: 'filmlab-backend' }
            : [
                {
                  id: 1,
                  film: 'Kodak TRI-X 400',
                  developer: 'Adonal 1+50',
                  ei: 400,
                  pushStops: 0,
                  temperatureC: 20,
                  timeSeconds: 840,
                  origin: 'manufacturer',
                },
              ],
      })),
    )

    render(<App />)

    expect(await screen.findByText('Kodak TRI-X 400 Adonal 1+50')).toBeInTheDocument()
  })
})
