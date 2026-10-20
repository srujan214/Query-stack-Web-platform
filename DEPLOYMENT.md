# QueryStack Deployment & Production Operations Guide

QueryStack is designed for modern containerized cloud deployments (Kubernetes, AWS ECS, or Docker Compose).

---

## 1. Single-Command Production Startup

### Docker Compose
```bash
# Build and run all services in daemon mode
docker compose up -d --build

# View real-time logs
docker compose logs -f backend frontend
```

### Checking Service Health
```bash
docker compose ps
```
Expected output:
```
NAME                   IMAGE                    STATUS
querystack-mysql       mysql:8.4                Up (healthy)
querystack-redis       redis:7-alpine           Up (healthy)
querystack-mailpit     axllent/mailpit:latest   Up
querystack-minio       minio/minio:latest       Up
querystack-backend     querystack-backend       Up
querystack-frontend    querystack-frontend      Up
```

---

## 2. Environment Variables Reference

| Variable | Default Value | Description |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://mysql:3306/querystack...` | MySQL JDBC connection string |
| `SPRING_DATASOURCE_USERNAME` | `querystack` | Database user |
| `SPRING_DATASOURCE_PASSWORD` | `querystack_secret` | Database password |
| `REDIS_HOST` | `redis` | In-memory cache host |
| `REDIS_PORT` | `6379` | In-memory cache port |
| `MAIL_HOST` | `mailpit` | SMTP mail server host |
| `MAIL_PORT` | `1025` | SMTP port |
| `AI_PROVIDER` | `demo` | AI engine: `demo`, `gemini`, `openai`, `ollama` |
| `AI_API_KEY` | *(empty)* | API key for external cloud LLM providers |
| `JWT_SECRET` | *(secure 32-byte string)* | Cryptographic HMAC secret for signing access JWTs |
| `CORS_ALLOWED_ORIGINS`| `http://localhost:3000` | Whitelisted cross-origin domains |

---

## 3. Reverse Proxy Configuration

Nginx handles edge traffic on port `80`:
- Serves static pre-compiled React 19 assets from `/usr/share/nginx/html`.
- Proxies `/api/` traffic directly to Spring Boot backend on `http://backend:8080/api/`.
- Buffering is disabled on `/api/ai/chat/stream` to guarantee sub-millisecond SSE chunk streaming.
- Proxies `/ws/` for WebSocket connections.
- Falls back to `index.html` on deep links for SPA client-side routing.
