import type { AgentTicketSummaryResponse, AgentTicketResponse } from '@/types/ticket'
import type { PageResponse } from '@/types/page'

export async function fetchTickets(
  page: number,
  size: number = 20,
  search?: string,
): Promise<PageResponse<AgentTicketSummaryResponse>> {
  const params = new URLSearchParams({
    page: String(page),
    size: String(size),
  })

  if (search?.trim()) {
    params.set('search', search.trim())
  }

  const response = await fetch(`/api/agent/tickets?${params}`)

  if (!response.ok) {
    throw new Error('Unable to retrieve tickets.')
  }

  return response.json()
}

export async function fetchTicket(ticketId: string): Promise<AgentTicketResponse> {
  const response = await fetch(`/api/agent/tickets/${encodeURIComponent(ticketId)}`)

  if (response.status === 404) {
    throw new Error('Ticket not found.')
  }

  if (!response.ok) {
    throw new Error('Unable to retrieve ticket.')
  }

  return response.json()
}
