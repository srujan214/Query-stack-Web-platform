# QueryStack REST API Specification

QueryStack exposes RESTful JSON endpoints conforming to OpenAPI 3.0 standards. All API endpoints are prefixed with `/api`.

Interactive Swagger UI documentation is available at:
```
http://localhost:8080/swagger-ui.html
```
Raw OpenAPI JSON schema:
```
http://localhost:8080/api-docs
```

---

## 1. Authentication Endpoints (`/api/auth`)

| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| `POST` | `/api/auth/register` | Register a new user account | No |
| `POST` | `/api/auth/login` | Login with username/email and password | No |
| `POST` | `/api/auth/refresh` | Refresh access token using HttpOnly cookie | Yes (Cookie) |
| `POST` | `/api/auth/logout` | Revoke active refresh session and clear cookie | Yes |
| `GET` | `/api/auth/me` | Retrieve profile of the authenticated user | Yes |
| `POST` | `/api/auth/verify-email` | Verify email address using token | No |
| `POST` | `/api/auth/forgot-password` | Request password reset email | No |
| `POST` | `/api/auth/reset-password` | Set new password with reset token | No |

### Request Sample: `POST /api/auth/login`
```json
{
  "identifier": "srujan",
  "password": "Password123!"
}
```

### Response Sample:
```json
{
  "success": true,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": 1,
      "username": "srujan",
      "displayName": "Srujan",
      "email": "srujan@querystack.dev",
      "reputation": 560,
      "level": 12,
      "role": "USER",
      "emailVerified": true,
      "badges": []
    }
  },
  "timestamp": "2026-10-20T12:00:00Z"
}
```

---

## 2. Questions Endpoints (`/api/questions`)

| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| `GET` | `/api/questions` | Get paginated questions feed (`feed=hot\|new\|top\|unanswered`) | Optional |
| `GET` | `/api/questions/{slug}` | Get single question details by URL slug | Optional |
| `POST` | `/api/questions` | Ask a new question | Yes |
| `PUT` | `/api/questions/{id}` | Update question title, content, or tags | Yes (Author) |
| `DELETE` | `/api/questions/{id}` | Delete question and associated answers | Yes (Author/Admin) |
| `POST` | `/api/questions/drafts` | Save or update in-progress question draft | Yes |
| `GET` | `/api/questions/drafts` | Fetch saved question draft | Yes |

---

## 3. Answers Endpoints (`/api/answers`)

| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| `GET` | `/api/answers/question/{id}` | List answers for a question (`sortBy=accepted\|votes\|newest`) | Optional |
| `POST` | `/api/answers/question/{id}` | Submit an answer to a question | Yes |
| `PUT` | `/api/answers/{id}` | Edit an answer | Yes (Author) |
| `DELETE` | `/api/answers/{id}` | Delete an answer | Yes (Author/Admin) |
| `POST` | `/api/answers/{id}/accept` | Accept an answer as verified solution | Yes (Question Author) |

---

## 4. Votes & Bookmarks (`/api/votes`, `/api/bookmarks`)

| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| `POST` | `/api/votes` | Cast or toggle vote (`targetType: QUESTION\|ANSWER`, `voteType: 1\|-1`) | Yes |
| `POST` | `/api/bookmarks/toggle/{questionId}` | Toggle question bookmark | Yes |

---

## 5. AI Assistant Endpoints (`/api/ai`)

| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| `GET` | `/api/ai/capabilities` | Inspect active AI provider and supported features | No |
| `POST` | `/api/ai/improve-question` | Analyze title, readability, missing context, and duplicates | Optional |
| `POST` | `/api/ai/explain-answer` | Generate beginner, technical, or code explanations | Optional |
| `GET` | `/api/ai/chat/stream` | Server-Sent Events (SSE) AI streaming chat endpoint | Optional |

---

## 6. Reputation & Gamification (`/api/reputation`)

| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| `GET` | `/api/reputation/progress` | Get current user XP, Level, and streak | Yes |
| `GET` | `/api/reputation/progress/{userId}` | Get gamification tier of specified user | No |
| `GET` | `/api/reputation/ledger` | Paginated immutable reputation ledger transactions | Yes |

---

## 7. Moderation & Admin (`/api/moderation`, `/api/admin`)

| Method | Endpoint | Description | Required Role |
|---|---|---|---|
| `POST` | `/api/moderation/reports` | Submit abuse or spam report | `USER` |
| `GET` | `/api/moderation/reports` | Get moderation queue | `MODERATOR`, `ADMIN` |
| `POST` | `/api/moderation/reports/resolve` | Resolve report (`DISMISS`, `DELETE_CONTENT`, `BAN_USER`) | `MODERATOR`, `ADMIN` |
| `GET` | `/api/admin/overview` | Platform telemetry and analytics | `ADMIN` |
