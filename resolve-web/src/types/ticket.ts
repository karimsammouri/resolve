export type TicketStatus = 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'ARCHIVED'

export type MessageSenderType = 'CUSTOMER' | 'STAFF' | 'AI'

export interface CreateTicketRequest {
  customerName: string
  customerEmail: string
  messageSubject: string
  messageBody: string
}

export interface CreateTicketResponse {
  ticketId: number
  subject: string
  status: TicketStatus
  createdAt: string
}

export interface ViewTicketResponse {
  ticketId: number
  subject: string
  status: TicketStatus
  customerName: string
  customerEmail: string
  messages: ViewMessageResponse[]
}

export interface AddMessageRequest {
  body: string
}

export interface ViewMessageResponse {
  messageId: number
  senderType: MessageSenderType
  senderName: string
  body: string
  createdAt: string
}

export interface AgentTicketSummaryResponse {
  ticketId: number
  subject: string
  status: TicketStatus
  customerName: string
  customerEmail: string
  assignedAgentName: string | null
  hasUnreadCustomerMessage: boolean
  createdAt: string
  updatedAt: string
}

export interface AgentTicketResponse {
  ticketId: number
  subject: string
  status: TicketStatus
  customerName: string
  customerEmail: string
  assignedAgentId: number | null
  assignedAgentName: string | null
  hasUnreadCustomerMessage: boolean
  createdAt: string
  updatedAt: string
  messages: AgentMessageResponse[]
}

export interface AgentMessageRequest {
  body: string
  isInternalNote: boolean
}

export interface AgentMessageResponse {
  messageId: number
  senderType: MessageSenderType
  senderName: string
  body: string
  isInternalNote: boolean
  createdAt: string
}

export interface AssignableAgentResponse {
  userId: number
  name: string
}
