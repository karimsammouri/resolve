export interface KnowledgeDocumentSummaryResponse {
  id: number
  filename: string
  uploadedById: number
  uploadedByName: string
  createdAt: string
}

export interface KnowledgeDocumentResponse extends KnowledgeDocumentSummaryResponse {
  content: string
}
