# QueryStack — Next-Generation Community Knowledge Platform

> **Ask Better. Learn Faster. Build Together.**

[![Java 25](https://img.shields.io/badge/Java-25-orange.svg?logo=openjdk)](https://openjdk.org/projects/jdk/25/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.3-brightgreen.svg?logo=springboot)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-19.0-blue.svg?logo=react)](https://react.dev/)
[![MySQL 8.4 LTS](https://img.shields.io/badge/MySQL-8.4%20LTS-00758F.svg?logo=mysql)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-7%20Cache-red.svg?logo=redis)](https://redis.io/)
[![Tailwind CSS](https://img.shields.io/badge/Tailwind-3.4-38B2AC.svg?logo=tailwind-css)](https://tailwindcss.com/)
[![License](https://img.shields.io/badge/License-MIT-purple.svg)](LICENSE)

QueryStack is a full-stack, enterprise-grade community knowledge-sharing platform inspired by the strengths of Stack Overflow, Quora, and Reddit — re-engineered to eliminate common weaknesses such as repetitive duplicate questions, toxic unhelpful debates, outdated unverified code, and lack of guided AI reasoning.

Built from scratch with **Java 25**, **Spring Boot 3.4**, **React 19**, **MySQL 8.4 LTS**, and **Redis**, QueryStack presents a futuristic, dark-mode developer experience with verified solutions, gamified reputation hierarchies, and integrated multi-model AI streaming.

---

## 🌟 Key Features

### 1. High-Performance Three-Column Platform
- **Futuristic Glassmorphic Dark UI**: Custom color system matching high-end developer IDEs (`#060B16` background, `#101C30` card surface, `#6554FF` purple accent, `#318BFF` cyan accent, `#00D4A4` emerald green accent).
- **Three-Column Layout**: Left navigation with gamification widgets & quick actions; Center adaptive feed with Markdown support; Right live widgets for AI assistance, trending tags, daily quests, and real-time contributor leaderboards.
- **Mobile-First Responsive Experience**: PWA manifest, collapsed mobile drawer, and touch-friendly bottom navigation.

### 2. Deep AI Copilot Integration
- **Streaming Knowledge Copilot**: Interactive Server-Sent Events (SSE) chat powered by an extensible provider layer (Ollama local, Google Gemini, OpenAI-compatible models, and offline deterministic demo engine).
- **AI Question Pre-Submission Enhancer**: Automatically scores title clarity, suggests missing reproduction steps, flags duplicate questions before publication, and recommends topic tags.
- **AI Multi-Level Answer Explanations**: 1-click explanation modes for any community answer:
  - *Beginner-Friendly*: Demystifies complex terminology.
  - *Technical*: In-depth architecture breakdown.
  - *Code Breakdown*: Step-by-step logic tracing.

### 3. Gamification & Reputation Ledger
- **Tiered Progression Engine**: XP accrual, Level 1 through 50 with level titles (e.g. *Staff Engineer*, *Systems Architect*).
- **Transparent Audit Ledger**: Every upvote, accepted solution, and badge award is persisted as an immutable reputation ledger transaction.
- **Badges System**: 10 core achievements with category tags (`COMMUNITY`, `TECHNICAL`, `SPEED`).

### 4. Enterprise Security & Moderation
- **JWT Authentication with Refresh Sessions**: Short-lived access tokens, secure HttpOnly refresh cookies, and session invalidation.
- **Role-Based Access Control (RBAC)**: Fine-grained permissions across `USER`, `MODERATOR`, and `ADMIN`.
- **Active Moderation Queue**: Report flagging, content removal, user warning, and account suspension capabilities.

---

## 🏗️ Architecture & Tech Stack

| Layer | Technologies |
|---|---|
| **Backend Runtime** | Java 25 JDK, Spring Boot 3.4.3, Spring Security 6, Spring Data JPA, Hibernate, Flyway Migrations |
| **Frontend SPA** | React 19, TypeScript (strict mode), Vite, Tailwind CSS, Lucide Icons, Zustand, TanStack Query, Recharts, React-Markdown |
| **Databases & Cache** | MySQL 8.4 LTS (Primary Relational Core), Redis 7 (Speed Cache & Rate Limiting) |
| **Object & Email** | MinIO Object Storage, Mailpit SMTP Server |
| **AI Layer** | Provider-agnostic streaming abstraction (Google Gemini, OpenAI, Ollama, Local Engine) |
| **DevOps & Containers**| Docker, Docker Compose, Nginx Reverse Proxy, GitHub Actions CI |

---

## 🚀 Quick Start (Single Command via Docker)

### Prerequisites
- Docker Engine 24+ and Docker Compose v2+
- Git

### Launch Platform
```bash
# Clone the repository
git clone https://github.com/your-org/QueryStack.git
cd QueryStack

# Start all 6 orchestrated services
docker compose up --build
```

Access the applications:
- **Frontend Application**: [http://localhost:3000](http://localhost:3000)
- **Backend REST API**: [http://localhost:8080](http://localhost:8080)
- **Swagger OpenAPI 3 Docs**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **Mailpit Web Mailbox**: [http://localhost:8025](http://localhost:8025)
- **MinIO Console**: [http://localhost:9001](http://localhost:9001) (`minioadmin` / `minioadmin`)

---

## 💻 Local Development Setup (Without Docker)

### 1. Database & Cache
Ensure MySQL 8.4 is running on port `3306` with database `querystack` and Redis is on port `6379`.

### 2. Backend (Java 25)
```bash
cd backend
mvn clean test
mvn spring-boot:run
```

### 3. Frontend (React 19)
```bash
cd frontend
npm install
npm run dev
```
Open [http://localhost:3000](http://localhost:3000) in your browser.

---

## 🔑 Pre-Seeded Demo Accounts

The database seeder automatically initializes realistic accounts on first startup:

| Role | Username | Password | Notes |
|---|---|---|---|
| **Staff Engineer** | `srujan` | `Password123!` | Level 12, 560 XP, Staff Architect badge |
| **Administrator** | `admin` | `Password123!` | Access to Admin Dashboard & Moderation Queue |
| **Top Contributor** | `dev_king` | `Password123!` | Leaderboard rank #1, 2,450 XP |
| **AI Specialist** | `priya_m` | `Password123!` | 1,820 XP |

*(A 1-click login button is also provided directly on the Sign In modal for testing).*

---

## 📚 Project Documentation

- [ARCHITECTURE.md](ARCHITECTURE.md) — Comprehensive technical design & layer topology.
- [API_DOCUMENTATION.md](API_DOCUMENTATION.md) — Complete OpenAPI endpoint specifications.
- [DATABASE_DESIGN.md](DATABASE_DESIGN.md) — Relational schema, indices, Flyway migrations, and ERD.
- [SECURITY.md](SECURITY.md) — Authentication flow, JWT rotation, CSRF, XSS, and RBAC policies.
- [DEPLOYMENT.md](DEPLOYMENT.md) — Multi-stage container builds, Nginx reverse proxy, and environment configs.
- [TESTING.md](TESTING.md) — JUnit 5, Mockito, and Vitest automated test suites.
- [PROJECT_REPORT.md](PROJECT_REPORT.md) — Computer Science final-year comprehensive academic report.
- [DEMO_GUIDE.md](DEMO_GUIDE.md) — Step-by-step evaluator script and live demonstration guide.
