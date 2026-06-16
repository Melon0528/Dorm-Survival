import type { GameState, PageSubmit } from '../types/game'

async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const res = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })
  if (!res.ok) {
    let message = `HTTP ${res.status}`
    try {
      const body = await res.json()
      if (body.message) message = body.message
    } catch {
      /* ignore */
    }
    throw new Error(message)
  }
  return res.json()
}

export async function createGame(): Promise<GameState> {
  return request<GameState>('/api/game/new', { method: 'POST' })
}

export async function fetchGame(gameId: string): Promise<GameState> {
  return request<GameState>(`/api/game/${gameId}`)
}

export async function nextPage(gameId: string, submit?: PageSubmit): Promise<GameState> {
  const body: Record<string, unknown> = {}
  if (submit?.ration) {
    body.ration = {
      foodRecipientIds: submit.ration.foodRecipientIds,
      waterRecipientIds: submit.ration.waterRecipientIds,
      medicineRecipientIds: submit.ration.medicineRecipientIds,
    }
  }
  if (submit?.exploration) {
    body.exploration = submit.exploration
  }
  if (submit?.eventChoiceIndex !== undefined) {
    body.eventChoiceIndex = submit.eventChoiceIndex
  }
  return request<GameState>(`/api/game/${gameId}/page/next`, {
    method: 'POST',
    body: Object.keys(body).length ? JSON.stringify(body) : undefined,
  })
}

export async function previousPage(gameId: string): Promise<GameState> {
  return request<GameState>(`/api/game/${gameId}/page/prev`, { method: 'POST' })
}

export async function acceptRecruit(gameId: string, recruitId: string): Promise<GameState> {
  return request<GameState>(`/api/game/${gameId}/recruits/${recruitId}/accept`, { method: 'POST' })
}

export async function rejectRecruit(gameId: string, recruitId: string): Promise<GameState> {
  return request<GameState>(`/api/game/${gameId}/recruits/${recruitId}/reject`, { method: 'POST' })
}
