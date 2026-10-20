# QueryStack Platform Architecture

## 1. Architectural Philosophy

QueryStack is engineered as a **Modular Monolith** designed for high throughput, sub-50ms API response latency, and low operational overhead. It blends strict hexagonal separation of concerns with modern event-driven and streaming constructs.

```
                      +------------------------------------+
                      |            Client Tier             |
                      |  React 19 + TypeScript + Zustand   |
                      |   Vite SPA + Service Worker (PWA)  |
                      +-----------------+------------------+
                                        |
                            HTTP/REST & SSE & WS
                                        |
                      +-----------------v------------------+
                      |         Reverse Proxy / Edge       |
                      |      Nginx (SSL, Gzip, Routing)    |
                      +-----------------+------------------+
                                        |
                      +-----------------v------------------+
                      |       Backend Core (Java 25)       |
                      |          Spring Boot 3.4           |
                      |                                    |
                      |  +------------------------------+  |
                      |  | Security & Auth (JWT, RBAC)  |  |
                      |  +------------------------------+  |
                      |  | Domain Modules:              |  |
                      |  | - Question & Draft Service   |  |
                      |  | - Answer & Solution Engine   |  |
                      |  | - Gamification & Reputation  |  |
                      |  | - Multi-Model AI Service     |  |
                      |  | - Search & Community Hub     |  |
                      |  +------------------------------+  |
                      +-------+-------------------+--------+
                              |                   |
            +-----------------+                   +-----------------+
            |                                                       |
  +---------v----------+                                  +---------v----------+
  |   Relational DB    |                                  |   In-Memory Cache  |
  |    MySQL 8.4 LTS   |                                  |      Redis 7       |
  |  InnoDB, ACID,     |                                  |  Tokens, Feeds,    |
  |  Flyway Migrations |                                  |  Rate Limiting     |
  +--------------------+                                  +--------------------+
```

---

## 2. Component Breakdown

### 2.1 Backend Modules (`com.querystack.*`)

| Module | Core Responsibility |
|---|---|
| `auth` | User registration, login, JWT issuance, refresh session rotation, password resets. |
| `security` | `SecurityFilterChain`, `JwtAuthenticationFilter`, custom `UserPrincipal`. |
| `question` | Question authoring, Markdown storage, feed sorting (`hot`, `new`, `top`, `unanswered`), drafts. |
| `answer` | Answer submission, solution acceptance constraints, comment threading. |
| `vote` | Atomic upvoting/downvoting calculations, rollback guards, reputation event dispatching. |
| `reputation` | XP levels, level titles, badge allocation, and immutable reputation ledger transactions. |
| `community` | Topic-based communities, membership joins, community-scoped feeds. |
| `tag` | Tag directory, indexing, and trending count tracking. |
| `search` | Multi-entity fuzzy matching across questions, tags, users, and communities. |
| `ai` | Agnostic AI abstraction layer providing question enhancement, answer explanations, and SSE chat streaming. |
| `moderation`| Flagged abuse reports, resolution actions, account warnings, content deletion. |
| `admin` | Real-time system telemetry and platform analytics. |

### 2.2 Frontend Architecture (`frontend/src/*`)

- **State Management**:
  - `authStore`: User profile, authentication tokens, demo accounts, role checks.
  - `uiStore`: Global modals (Command Palette, Auth Modal), active filters, mobile drawer.
- **Service Layer**:
  - `api.ts`: Native fetch client wrapper with bearer auth headers, error parsing, and SSE streaming reader.
  - Domain services (`questionService`, `aiService`, `userService`, etc.) mirroring backend REST contracts.
- **Visual System**:
  - Glassmorphic card surfaces (`.glass-card`), high-contrast typography, and dark neon accents (`#6554FF`, `#318BFF`, `#00D4A4`).

---

## 3. Data Flow & Transaction Boundaries

1. **Question Voting Flow**:
   - Client sends `POST /api/votes` with `targetType: QUESTION`, `targetId`, `voteType: +1`.
   - `VoteService` checks if a vote already exists for `(userId, targetType, targetId)` inside an `@Transactional` block.
   - Calculates differential, updates `vote_count` on target, and dispatches a `ReputationTransaction` (+10 XP to question author).
   - Redis feed cache key is invalidated.
   - Returns updated total and user vote state.

2. **Accepted Answer Solution Flow**:
   - Question author invokes `POST /api/answers/{id}/accept`.
   - Validates that `currentUser.id == question.author.id`.
   - Unmarks any previously accepted answer for this question and marks the target answer as `is_accepted = true`.
   - Awards +25 XP to the answer author and +5 XP to the question author for marking a solution.
   - Emits an asynchronous notification to the answer author.

3. **AI Streaming Flow**:
   - Client opens `GET /api/ai/chat/stream?message=...` using `EventSource`.
   - `AiController` produces a `text/event-stream` `SseEmitter`.
   - `AiService` uses Java virtual threads / asynchronous executor to stream response chunks.
   - Emits `data: [DONE]` on completion to close stream cleanly.
