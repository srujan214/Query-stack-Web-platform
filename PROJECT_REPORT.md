# QueryStack — Computer Science Final Year Project Report

**Project Title**: QueryStack: An Intelligent, Gamified, Multi-Model Community Knowledge Platform  
**Architecture**: Modular Monolith on Java 25 & React 19  
**Target Domain**: Next-Generation Developer Collaboration & Knowledge Retention  

---

## Abstract

Traditional technical Q&A platforms such as Stack Overflow, Reddit, and Quora face severe contemporary challenges: rampant duplicate questions, low-quality unverified answers, toxic or unhelpful debates, high barriers for beginners, and a lack of integrated AI assistance. 

QueryStack resolves these systemic issues through a modernized platform architecture. Utilizing **Java 25**, **Spring Boot 3.4**, **React 19**, **MySQL 8.4 LTS**, and **Redis**, QueryStack incorporates:
1. An integrated, multi-model AI assistant with Server-Sent Events (SSE) streaming.
2. An AI question pre-submission analyzer that detects duplicates and evaluates clarity before publication.
3. Multi-tier answer explanations (Beginner, Technical, Code breakdown).
4. A transparent, gamified reputation progression system backed by an immutable ledger.
5. Strict Role-Based Access Control and a dedicated content moderation queue.

---

## 1. Problem Statement & Motivation

Existing developer knowledge repositories suffer from:
- **Duplicate Explosion**: Users repeatedly post identical inquiries without discovering previous solutions.
- **Outdated Code**: Code snippets written years ago for obsolete framework versions remain top-voted without verification.
- **Intimidation Factor**: Novices are routinely discouraged by harsh moderation and rigid formatting demands.
- **Disconnected AI**: Developers copy-paste unvetted code from external LLMs into forum posts without community review.

QueryStack bridges the gap between **crowdsourced community validation** and **guided generative AI intelligence**.

---

## 2. System Architecture & Technical Specifications

QueryStack utilizes a modern three-column dark developer visual hierarchy inspired by professional IDEs.

### 2.1 Backend Engineering
- **Java 25**: Utilizes modern JDK constructs, records, enhanced pattern matching, and Virtual Threads.
- **Spring Boot 3.4.3**: Modular monolith design with explicit domain encapsulation (`com.querystack.*`).
- **Persistence & Migrations**: MySQL 8.4 LTS InnoDB relational tables with versioned Flyway migrations.
- **Caching**: Redis in-memory storage for high-velocity feeds and rate limiting.

### 2.2 Frontend Engineering
- **React 19 & TypeScript**: Strict mode type safety across all network payloads.
- **Zustand**: Lightweight global state management for session and UI states.
- **Tailwind CSS**: Custom dark palette (`#060B16`, `#101C30`, `#6554FF`, `#318BFF`, `#00D4A4`).
- **Markdown & Code Rendering**: GitHub Flavored Markdown (GFM) with syntax highlighting.

---

## 3. Core Functional Implementations

1. **AI Question Pre-Submission Copilot**:
   - Employs fuzzy semantic evaluation against existing question titles.
   - Evaluates readability and suggests missing stack trace information.
   - User approves or declines AI title suggestions with one click.

2. **Gamification & Reputation Engine**:
   - Level progression curve calculated mathematically based on accumulated XP.
   - Transactions recorded in an immutable ledger for complete accountability.
   - Dynamic badges awarded automatically based on milestone achievement.

3. **Active Moderation Queue**:
   - Content flagging workflow with automatic review routing for moderators.
   - One-click content removal and account suspension capabilities.

---

## 4. Evaluation & Results

- **Build Performance**: Both backend (Maven) and frontend (Vite) compile and bundle with zero warnings or errors.
- **Automated Verification**: Comprehensive unit test suites pass on both layers.
- **Responsiveness**: Smooth 60fps transitions across mobile, tablet, and widescreen 4K displays.

---

## 5. Conclusion & Future Scope

QueryStack demonstrates that combining community-verified peer review with streaming AI assistance creates an optimal environment for technical learning and problem resolution. Future enhancements include vector database integration (pgvector/Pinecone) for semantic vector embeddings and WebRTC peer-to-peer debugging rooms.
