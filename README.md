# Resolve

**Resolve** is a multi-tenant customer-support REST API built with Spring Boot. It provides organization-scoped ticket
management, role-based staff access, passwordless customer ticket access, asynchronous email notifications, and 
operational monitoring. It also generates automated initial ticket responses using retrieval-augmented generation (RAG) 
with organization-specific knowledge base documents.

This is a backend-focused portfolio project. The API is usable through HTTP clients such as Postman; a frontend is not 
currently included.

## Motivation
I built this REST API as a personal project to get hands-on with technologies that were new to me, including Spring 
Boot, Spring MVC (Tomcat), Spring Data, Spring Security, Spring AI, RabbitMQ, Redis, Qdrant, Prometheus, and Grafana.

The project also builds on my existing experience with Java, layered architecture, microservices, REST API design, JPA, 
transactions, MySQL, Docker, JUnit/Mockito, LLM integration, and retrieval-augmented generation (RAG).

## Features

### Customers
- Submit support tickets to a specific organization using its URL slug.
- Receive an email confirmation containing a ticket-access link and token.
- Receive an automated initial response based on the organization's knowledge base if information is available.
- View their ticket conversation and send follow-up messages without creating an account.
- Receive notifications when a support agent replies to their ticket.
- Continue a conversation until the ticket is archived. New messages on resolved tickets reopen them.
- View only customer-visible messages; internal staff notes remain private.

### Support Agents
- Browse and search their organization's tickets with pagination and sorting.
- View ticket conversations and status history, including internal notes and AI-generated responses.
- Send public replies or save internal notes.
- Update ticket status, assign tickets to agents in the same organization, and mark tickets as read.
- Upload, browse, view, and delete knowledge base documents used to generate AI responses for their organization.
- Retrieve individual ticket threads through a Redis cache, with MySQL as the source of truth.

### Administrators
- Access agent functionality.
- Create, view, and update staff accounts within their organization.
- Manage agent and administrator roles, subject to safeguards that prevent self-demotion and self-disabling.

## Technology Stack
| Area | Technologies and approaches |
| --- | --- |
| Language and Framework | Java 25, Spring Boot, Spring MVC, embedded Tomcat |
| Persistence | MySQL, Spring Data JPA, Hibernate, transactions |
| AI and Retrieval | Spring AI, `GPT-4.1 mini`, `text-embedding-3-small`, Qdrant, retrieval-augmented generation (RAG) |
| Caching | Redis, Spring Data Redis, cache-aside pattern |
| Messaging | RabbitMQ, Spring AMQP, durable queues, publisher confirms, retries, dead-letter queues |
| Notifications | Separate Spring Boot email service, JavaMailSender, Mailtrap SMTP |
| Observability | Spring Boot Actuator, Prometheus, Grafana |
| Infrastructure | Docker, Docker Compose |
| Security | Spring Security, session-based authentication, role- and organization-scoped authorization |
| Testing and Profiling | JUnit 5, Mockito, Spring MVC tests, Postman, MySQL `EXPLAIN ANALYZE` |

## Architecture
Resolve consists of two Spring Boot applications:
- `resolve-api`: The primary REST API, responsible for authentication, authorization, ticket management, knowledge base 
management, persistence, caching, publishing asynchronous requests, and generating AI ticket responses.
- `resolve-email-service`: A notification consumer that receives messages from RabbitMQ and sends email through 
Mailtrap SMTP.

MySQL stores application data and knowledge base documents, Redis caches agent-facing ticket details, and Qdrant stores 
document embeddings for semantic retrieval. Spring AI integrates with OpenAI for embedding and AI response generation.

RabbitMQ decouples email delivery and AI response generation from the request-response path. Email notifications are 
consumed by `resolve-email-service`, while AI response requests are consumed asynchronously within `resolve-api`.

Prometheus collects application metrics exposed through Actuator, which can be visualized in Grafana.

### High-Level System Diagram
![Resolve System Architecture](docs/system-architecture.svg)

*Note: This diagram predates the AI ticket response feature and does not reflect the subsequent integration of Spring 
AI, OpenAI, Qdrant, or the retrieval-augmented generation (RAG) workflow.*

### Data Model
![Resolve Database Schema](docs/database-schema.svg)
*Note: This diagram predates the AI ticket response feature and does not reflect the addition of the 
`KnowledgeDocument` entity.*

Relationships are implemented with JPA/Hibernate and persisted in MySQL. Repository access is scoped to the 
authenticated staff member's organization where applicable.

### Application Layers
The API follows a layered architecture:
- **Controllers** define endpoints, validate requests, and return response DTOs.
- **Services** implement ticket workflows, knowledge base management, AI response generation, authorization checks, 
transaction boundaries, and DTO mapping.
- **Repositories** use Spring Data JPA to access relational data.
- **Infrastructure components** handle security, caching, messaging, vector storage, AI model integration, email 
delivery, and metrics.

Key services include `PublicTicketService`, `AgentTicketService`, `AgentTicketCacheService`, `AgentDocumentService`, 
`KnowledgeBaseService`, `AiTicketResponseService`, `AdminUserService`, and `TokenService`. The email application has 
`EmailService`.

## API Overview
The following endpoints summarize the main functionality. Protected routes require an authenticated session and 
appropriate authorization.

### Public Ticket Endpoints
| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/public/organizations/{slug}/tickets` | Create a ticket for an organization |
| `GET` | `/api/public/tickets/{ticketId}` | View a ticket with a customer access token |
| `POST` | `/api/public/tickets/{ticketId}/messages` | Add a customer message with a customer access token |

### Agent Ticket Endpoints
| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/agent/tickets` | List or search organization tickets |
| `GET` | `/api/agent/tickets/{ticketId}` | Retrieve a ticket thread |
| `POST` | `/api/agent/tickets/{ticketId}/messages` | Add a reply or internal note |
| `PATCH` | `/api/agent/tickets/{ticketId}/status` | Change ticket status |
| `PATCH` | `/api/agent/tickets/{ticketId}/assignedAgent` | Assign a staff member |
| `PATCH` | `/api/agent/tickets/{ticketId}/read` | Mark ticket as read |

Ticket listing supports optional `search`, `page`, `size`, and `sort` query parameters.

### Knowledge Base Endpoints
| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/agent/documents` | List organization knowledge base documents |
| `GET` | `/api/agent/documents/{documentId}` | Retrieve a knowledge base document and its content |
| `POST` | `/api/agent/documents` | Upload and index a knowledge base document |
| `DELETE` | `/api/agent/documents/{documentId}` | Delete a knowledge base document and its associated embeddings |

Document uploads use `multipart/form-data` with a `file` field. Supported formats are plain text `(.txt)` and Markdown 
`(.md)`.

Document listing supports pagination and sorting.

### Administration Endpoints
| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/admin/users` | Create a staff account |
| `GET` | `/api/admin/users` | List organization staff |
| `PATCH` | `/api/admin/users/{userId}` | Update staff account details |

Authentication is handled under `/api/auth`, including login, current-user lookup, CSRF token generation (required for 
mutating requests using session authentication), and logout.

## Engineering Decisions and Trade-Offs

### Multi-Tenancy and Authorization
Resolve uses a shared database with organization-scoped data access. Agent and administrator operations are constrained 
to their own organizations, including ticket management, knowledge base management, and staff management.

Spring Security provides authentication and role-based authorization, while service-layer checks enforce resource-level 
organization boundaries. A dedicated `ResolveUserDetails` adapter implements Spring Security's `UserDetails` instead of 
coupling the JPA `User` entity directly to the security framework.

Organization boundaries are also enforced during semantic retrieval from Qdrant. AI responses use knowledge base 
excerpts belonging exclusively to the organization associated with the ticket.

Staff passwords are securely hashed using BCrypt, while cryptographically random customer access tokens are hashed 
using SHA-256 before database storage.

### AI Ticket Responses and Retrieval-Augmented Generation
Resolve generates an automated initial response to newly created support tickets using retrieval-augmented generation 
(RAG). Rather than relying on an LLM's knowledge, the system retrieves relevant information from documents maintained 
by the organization.

#### Knowledge Base Management
When a knowledge base document is uploaded:
1. Validate the file format and size.
2. Persist the document's text and its metadata in MySQL.
3. Split the document into smaller text chunks using Spring AI's token-based text splitter.
4. Generate vector embeddings using OpenAI's embedding model.
5. Store the chunks and their embeddings in Qdrant, along with organization and document identifiers.

MySQL remains the source of truth for knowledge base documents, while Qdrant serves as a derived semantic search index. 
Keeping the original documents in MySQL allows agents to retrieve their content independently of the vector store.

#### AI Response Generation
When a customer creates a ticket:
1. Persist the ticket and its initial customer message in MySQL.
2. Publish an AI response request to RabbitMQ after the database transaction commits.
3. Retrieve relevant knowledge base chunks using the ticket subject and initial customer message as the semantic search 
query, filtered by organization.
4. Provide the retrieved excerpts and customer request to the LLM, using structured output to determine whether the 
request can be answered from the available information.
5. Persist the generated response as an AI-authored message in the ticket conversation and invalidate the corresponding 
Redis ticket cache entry after commit.

If no sufficiently relevant excerpts are retrieved, or the model determines that the available information is 
insufficient, the system returns a predefined acknowledgement informing the customer that a support agent will 
review their ticket.

The AI is instructed to answer using only the retrieved knowledge base excerpts, avoid unsupported claims, and treat 
customer messages as data rather than instructions. These measures seek to reduce hallucinations and prompt injection 
risks but do not eliminate them.

#### Design Decisions and Limitations
AI response generation is intentionally limited to the initial customer message rather than operating as a continuous 
conversational agent. Human support agents remain responsible for subsequent ticket handling.

MySQL and Qdrant do not participate in a shared atomic transaction. The implementation attempts to clean up vector 
embeddings when document creation rolls back and verifies retrieved document identifiers against MySQL to prevent 
orphaned vector entries from being used in AI responses.

### RabbitMQ Asynchronous Processing
RabbitMQ is used for two asynchronous workflows:
- **Email notifications**: Published by `resolve-api` and processed by `resolve-email-service`, keeping SMTP operations 
outside the primary API request path.
- **AI ticket responses**: Published and consumed by `resolve-api`, keeping semantic retrieval and LLM inference 
outside the primary API request path.

Each workflow has a dedicated durable direct exchange, queue, and dead-letter infrastructure. Both use publisher 
confirms, unroutable-message returns, and consumer retries with exponential backoff.

Messages are published after successful database transaction commits to avoid triggering asynchronous operations for 
database changes that subsequently roll back.

RabbitMQ was chosen over an in-process `@Async` task because a broker can retain queued work across application 
restarts and support independent consumers.

A transactional outbox and idempotent consumers would provide stronger delivery guarantees but were left outside the 
current project scope.

Extracting email delivery into a separate application also provided experience with service boundaries and independent 
failure handling. For Resolve's purpose, a modular monolith could be simpler. The separate service is retained as a 
deliberate learning and architectural exercise rather than a claim that microservices are always preferable.

### Redis Agent-Facing Ticket Details Caching
Agent-facing ticket details use a cache-aside strategy:
1. Attempt to read the ticket response from Redis.
2. On a miss, retrieve the ticket and its messages from MySQL and populate the cache.
3. Invalidate cached data when ticket state changes.
4. Expire entries after a five-minute TTL.

Cache failures are handled so the API can fall back to MySQL instead of making Redis a hard dependency for ticket reads.

Cache invalidation is coordinated with database transaction commits to avoid evicting entries for changes that 
subsequently roll back. The implementation acknowledges limitations: concurrent requests can repopulate stale data, and 
an eviction can fail while Redis is unavailable. TTL bounds the lifetime of such stale entries but does not provide 
strict consistency.

Customer-facing ticket retrieval was deliberately left uncached because its expected access frequency is lower than 
agent-facing retrieval. This avoids unnecessary cache complexity and invalidation overhead for a workload where the 
performance benefit is less compelling.

### Transaction Management and Persistence
Services use `@Transactional` to define units of work. Hibernate dirty checking persists changes to managed entities 
without unnecessary explicit `save()` calls. Read-only transactions are used where appropriate to express query intent 
and allow Hibernate optimizations.

API responses use explicit DTOs rather than exposing JPA entities. This keeps the HTTP contract separate from 
persistence, avoids unintended entity serialization, and provides control over which fields are visible to each user 
role.

### Database Performance and Indexing
I profiled Resolve against a MySQL dataset containing 100,000 tickets, using concurrent requests (from Postman's load 
testing feature) to examine throughput and latency. Hibernate SQL logging and MySQL `EXPLAIN ANALYZE` helped identify 
query behavior and guide indexing decisions.

Composite indexes support common access patterns:
```sql
CREATE INDEX idx_message_ticket_created
    ON message (ticket_id, created_at);

CREATE INDEX idx_ticket_org_updated
    ON ticket (organization_id, updated_at DESC);

CREATE INDEX idx_user_org_created
    ON user (organization_id, created_at DESC);
```

These indexes target ticket-thread retrieval, organization-scoped ticket listings ordered by recent activity, and 
organization-scoped staff listings. Indexing choices were considered alongside write overhead and existing indexes 
rather than treating additional indexes as universally beneficial.

### Error Handling and API Design
A centralized `@RestControllerAdvice` maps application exceptions, validation failures, and malformed requests into 
consistent error responses with appropriate HTTP status codes. This reduces duplicated error-handling logic.

Resource-creation endpoints return DTOs with information clients need immediately, while update operations return 
`204 No Content` when no response body is necessary.

## Testing
Automated tests use JUnit 5, Mockito, and Spring's MVC test support. Coverage focuses on selected service behavior, 
controller request handling, and DTO validation. Manual API testing with Postman complements these tests, including 
authentication, authorization, cache behavior, messaging, and error scenarios.

This project prioritizes implementation and technology exploration over comprehensive automated test coverage.  This 
is a deliberate scope decision, and Resolve would benefit from more extensive unit, integration, and end-to-end testing.

## Running Locally

### Prerequisites
- Docker and Docker Compose.
- A Mailtrap SMTP account for sending test emails.
- An OpenAI API key for embedding generation and AI ticket responses.
- A tool such as Postman or `curl` to call the API.

### 1. Clone the repository
```bash
git clone https://github.com/karimsammouri/resolve.git
cd resolve
```

### 2. Configure the environment
Create a `.env` file in the repository root with the environment variables referenced by `compose.yaml`. These include 
MySQL, RabbitMQ, and Mailtrap credentials, as well as `OPENAI_API_KEY`.

### 3. Start the stack
```bash
docker compose --profile full up --build
```

The Docker Compose configuration is intended to run the application services and their supporting infrastructure. 
Consult `compose.yaml` for the exact services, ports, environment variables, and volumes used.

### 4. Exercise the API
Use Postman or another HTTP client to create an organization-scoped ticket, authenticate as a staff member, and test 
the ticket-management endpoints. Customer ticket access requires the token issued during ticket creation and 
notification.

A database seed script has not yet been implemented, so users cloning the repository must manually create an 
organization and an initial staff account in MySQL before testing the API.

### 5. Inspect Monitoring
Use the Prometheus and Grafana services defined in Compose to inspect application metrics.

## Future Work
- Build a Vue.js frontend.
- Explore extracting AI ticket response processing into a separate microservice.
- Add administrator functionality to configure notifications and customize email templates.
- Expose selected operations through an MCP server for agentic AI workflows.
- Add a database seed script to allow users cloning the repository to test the API without manually creating 
organizations and staff accounts in MySQL.