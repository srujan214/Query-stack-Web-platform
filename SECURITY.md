# QueryStack Security Architecture & Threat Model

QueryStack follows the **Zero Trust** security model and the OWASP Top 10 recommendations to ensure high integrity for user credentials, content, and reputation ledgers.

---

## 1. Authentication & Token Lifecycle

### 1.1 Dual-Token Architecture
```
+--------------------+        +--------------------+        +--------------------+
|   Login Request    | -----> | Generate Access    | -----> | Returns Short-lived|
| (username/password)|        | Token (JWT - 15m)  |        | Bearer Access JWT  |
+--------------------+        +--------------------+        +--------------------+
                                        |
                                        v
                              +--------------------+        +--------------------+
                              | Generate Refresh   | -----> | Set HttpOnly,      |
                              | Session in DB/Redis|        | Secure, SameSite   |
                              +--------------------+        | Cookie (7 days)    |
                                                            +--------------------+
```

1. **Access Token**:
   - Format: JSON Web Token (JWT) signed with HMAC-SHA256 (`HS256`).
   - Lifespan: 15 minutes.
   - Carries minimal claims: `sub` (user ID), `username`, `role`.
   - Never stored in insecure permanent storage.

2. **Refresh Token**:
   - Format: 64-character cryptographically random token string.
   - Lifespan: 7 days.
   - Stored in `refresh_sessions` table with user agent, IP hash, and revocation flag.
   - Delivered to browser via `HttpOnly`, `SameSite=Strict`, `Secure` cookie.
   - **Token Rotation**: Every refresh request rotates the refresh token and invalidates the previous session.

---

## 2. Authorization & RBAC Matrix

Role-Based Access Control is enforced at the controller and service layer via Spring Security `@PreAuthorize`:

| Resource / Action | Anonymous | `USER` | `MODERATOR` | `ADMIN` |
|---|---|---|---|---|
| Read Questions & Feeds | ✅ | ✅ | ✅ | ✅ |
| Upvote / Downvote | ❌ | ✅ | ✅ | ✅ |
| Ask Question / Submit Answer | ❌ | ✅ | ✅ | ✅ |
| Accept Verified Solution | ❌ | Author Only | Author/Admin | Author/Admin |
| Edit Own Content | ❌ | ✅ | ✅ | ✅ |
| Delete Own Content | ❌ | ✅ | ✅ | ✅ |
| View Moderation Queue | ❌ | ❌ | ✅ | ✅ |
| Resolve Reports & Ban Users | ❌ | ❌ | ✅ | ✅ |
| Access Admin Telemetry | ❌ | ❌ | ❌ | ✅ |

---

## 3. Defense-in-Depth Protections

### 3.1 Cross-Site Scripting (XSS) Prevention
- User-submitted Markdown is sanitized on both client-side and server-side.
- React DOM escapes raw HTML strings by default.

### 3.2 SQL Injection (SQLi) Prevention
- All relational operations utilize Hibernate / Spring Data JPA parameterized queries and Criteria API.
- Zero raw concatenated SQL strings exist in the codebase.

### 3.3 CSRF Protection
- Stateful cookie refresh endpoints utilize custom headers (`X-Requested-With`) and strict CORS policies.
- REST endpoints consuming Bearer tokens are stateless by design and immune to cross-origin credential reuse.

### 3.4 Rate Limiting & Abuse Prevention
- Sensitive auth endpoints (`/api/auth/login`, `/api/auth/register`) and voting endpoints are rate-limited via Redis token buckets to prevent brute-force credential stuffing and vote ballot stuffing.
