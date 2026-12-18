import type {
  CreateTicketRequest,
  CreateTicketResponse,
  ViewTicketResponse,
  AddMessageRequest,
  ViewMessageResponse,
} from '@/types/ticket'

export async function createTicket(
  organizationSlug: string,
  request: CreateTicketRequest,
): Promise<CreateTicketResponse> {
  const response = await fetch(
    `/api/public/organizations/${encodeURIComponent(organizationSlug)}/tickets`,
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(request),
    },
  )

  if (!response.ok) {
    throw new Error('Unable to create ticket. Please try again.')
  }

  return response.json()
}

export async function fetchTicket(ticketId: number, token: string): Promise<ViewTicketResponse> {
  const params = new URLSearchParams({ token })

  const response = await fetch(`/api/public/tickets/${ticketId}?${params}`)

  if (!response.ok) {
    throw new Error('Unable to access ticket. Please check your access link.')
  }

  return response.json()
}

export async function addMessage(
  ticketId: number,
  token: string,
  request: AddMessageRequest,
): Promise<ViewMessageResponse> {
  const params = new URLSearchParams({ token })

  const response = await fetch(`/api/public/tickets/${ticketId}/messages?${params}`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(request),
  })

  if (!response.ok) {
    throw new Error('Unable to send message. Please try again.')
  }

  return response.json()
}
