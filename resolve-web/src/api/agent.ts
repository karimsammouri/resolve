import type {
  TicketStatus,
  AgentTicketSummaryResponse,
  AgentTicketResponse,
  AgentMessageRequest,
  AgentMessageResponse,
  AssignableAgentResponse,
} from '@/types/ticket'
import type { KnowledgeDocumentResponse, KnowledgeDocumentSummaryResponse } from '@/types/document'
import type { PageResponse } from '@/types/page'
import type { CsrfToken } from '@/types/auth'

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

export async function fetchTicket(ticketId: number): Promise<AgentTicketResponse> {
  const response = await fetch(`/api/agent/tickets/${ticketId}`)

  if (response.status === 404) {
    throw new Error('Ticket not found.')
  }

  if (!response.ok) {
    throw new Error('Unable to retrieve ticket.')
  }

  return response.json()
}

export async function addMessage(
  ticketId: number,
  request: AgentMessageRequest,
  csrfToken: CsrfToken,
): Promise<AgentMessageResponse> {
  const response = await fetch(`/api/agent/tickets/${ticketId}/messages`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      [csrfToken.headerName]: csrfToken.token,
    },
    body: JSON.stringify(request),
  })

  if (!response.ok) {
    throw new Error('Unable to submit message.')
  }

  return response.json()
}

export async function changeStatus(
  ticketId: number,
  targetStatus: TicketStatus,
  csrfToken: CsrfToken,
): Promise<void> {
  const params = new URLSearchParams({ targetStatus })

  const response = await fetch(`/api/agent/tickets/${ticketId}/status?${params}`, {
    method: 'PATCH',
    headers: {
      [csrfToken.headerName]: csrfToken.token,
    },
  })

  if (!response.ok) {
    throw new Error('Unable to change ticket status.')
  }
}

export async function fetchAssignableAgents(): Promise<AssignableAgentResponse[]> {
  const response = await fetch('/api/agent/assignable-agents')

  if (!response.ok) {
    throw new Error('Unable to retrieve assignable agents.')
  }

  return response.json()
}

export async function assignAgent(
  ticketId: number,
  targetAgentId: number | null,
  csrfToken: CsrfToken,
): Promise<void> {
  const params = new URLSearchParams()

  if (targetAgentId !== null) {
    params.set('targetAgentId', String(targetAgentId))
  }

  const response = await fetch(`/api/agent/tickets/${ticketId}/assigned-agent?${params}`, {
    method: 'PATCH',
    headers: {
      [csrfToken.headerName]: csrfToken.token,
    },
  })

  if (!response.ok) {
    throw new Error('Unable to update assigned agent.')
  }
}

export async function markAsRead(ticketId: number, csrfToken: CsrfToken): Promise<void> {
  const response = await fetch(`/api/agent/tickets/${ticketId}/read`, {
    method: 'PATCH',
    headers: {
      [csrfToken.headerName]: csrfToken.token,
    },
  })

  if (!response.ok) {
    throw new Error('Unable to mark ticket as read.')
  }
}

export async function fetchDocuments(
  page: number,
  size: number = 20,
): Promise<PageResponse<KnowledgeDocumentSummaryResponse>> {
  const params = new URLSearchParams({
    page: String(page),
    size: String(size),
  })

  const response = await fetch(`/api/agent/documents?${params}`)

  if (!response.ok) {
    throw new Error('Unable to retrieve documents.')
  }

  return response.json()
}

export async function fetchDocument(documentId: number): Promise<KnowledgeDocumentResponse> {
  const response = await fetch(`/api/agent/documents/${documentId}`)

  if (response.status === 404) {
    throw new Error('Document not found.')
  }

  if (!response.ok) {
    throw new Error('Unable to retrieve document.')
  }

  return response.json()
}

export async function uploadDocument(
  file: File,
  csrfToken: CsrfToken,
): Promise<KnowledgeDocumentSummaryResponse> {
  const formData = new FormData()
  formData.append('file', file)

  const response = await fetch('/api/agent/documents', {
    method: 'POST',
    headers: {
      [csrfToken.headerName]: csrfToken.token,
    },
    body: formData,
  })

  if (!response.ok) {
    throw new Error('Unable to upload document.')
  }

  return response.json()
}

export async function deleteDocument(documentId: number, csrfToken: CsrfToken): Promise<void> {
  const response = await fetch(`/api/agent/documents/${documentId}`, {
    method: 'DELETE',
    headers: {
      [csrfToken.headerName]: csrfToken.token,
    },
  })

  if (!response.ok) {
    throw new Error('Unable to delete document.')
  }
}
