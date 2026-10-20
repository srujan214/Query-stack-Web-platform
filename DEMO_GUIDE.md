# QueryStack Live Demonstration & Evaluator Script

This guide outlines the ideal step-by-step demonstration walkthrough for project evaluators, professors, and technical reviewers.

---

## 1. Quick Demonstration Setup

### Option A: Launch with Docker (Fastest)
```bash
docker compose up -d --build
```
Open [http://localhost:3000](http://localhost:3000) in your browser.

### Option B: Local Dual-Terminal Run
- **Terminal 1 (Backend)**: `cd backend && mvn spring-boot:run`
- **Terminal 2 (Frontend)**: `cd frontend && npm run dev`

---

## 2. Step-by-Step Live Demo Script

### Step 1: Visual Identity & Three-Column Dashboard
- **What to show**:
  1. Open [http://localhost:3000](http://localhost:3000).
  2. Point out the futuristic developer dark aesthetic (`#060B16` background, `#101C30` glassmorphic cards, `#6554FF` purple and `#318BFF` cyan accents).
  3. Show the **Left Sidebar**: Brand logo, navigation items, Gamification progress widget (Srujan Level 12 / 560 XP with dynamic progress bar), and quick action buttons.
  4. Show the **Center Column**: "Better Questions. Deeper Answers." hero banner, feature pills, feed tabs (`Hot`, `New`, `Top`, `Unanswered`, `Following`), and rich question cards with tags and stats.
  5. Show the **Right Sidebar**: AI knowledge prompt box, trending tags (`#spring-boot`, `#java-25`, `#docker`), top contributors leaderboard, and daily quest tracker.

### Step 2: Instant 1-Click Demo Login
- **What to show**:
  1. Click **Sign In** in the top navbar.
  2. In the modal, click the **Srujan (Level 12)** 1-click button.
  3. Watch the user avatar in the top navbar and sidebar instantly update with an **Online** green status indicator and real reputation stats.

### Step 3: Global Command Palette (`Ctrl + K`)
- **What to show**:
  1. Press `Ctrl + K` (or click the top search bar).
  2. The search modal opens with backdrop blur.
  3. Type `Virtual Threads` or `Docker`.
  4. Real-time multi-entity search results appear instantly showing matching questions, tags, and users.
  5. Click any question to navigate directly.

### Step 4: Asking a Question with AI Copilot Assistance
- **What to show**:
  1. Click **+ Ask Question**.
  2. Enter title: `How to configure Virtual Threads in Spring Boot 3.4`
  3. Enter problem details in Markdown with a code snippet.
  4. Click **✨ Enhance with AI Copilot**.
  5. The AI Copilot side-panel evaluates title clarity, provides suggestions, recommends topic tags (`#spring-boot`, `#java-25`), and checks for duplicate questions!
  6. Click **Use this title** or **Add Tag** to demonstrate interactive AI assistance.
  7. Click **Review & Publish Question**.

### Step 5: Answer Voting, Solution Acceptance & Multi-Level AI Explanations
- **What to show**:
  1. Navigate to any question detail page.
  2. Demonstrate upvoting/downvoting with live counter updates and optimistic feedback.
  3. Point out the **Accepted Solution** banner.
  4. On an answer, click the **AI Explain** buttons:
     - Click **Beginner** → AI generates a simplified explanation avoiding jargon.
     - Click **Code Breakdown** → AI analyzes the syntax and runtime behavior.
  5. Add a constructive comment in the comments thread.

### Step 6: Dedicated AI Knowledge Studio (Streaming SSE)
- **What to show**:
  1. Click **AI Assistant** in the left sidebar.
  2. Notice the provider badge: `Local / Demo Engine (Streaming SSE)`.
  3. Type a technical question, e.g., `Explain Java 25 Scoped Values`.
  4. Watch the response stream onto the screen chunk by chunk via Server-Sent Events with syntax-highlighted code.

### Step 7: Contributor Leaderboard & Profile
- **What to show**:
  1. Click **Leaderboard** in the sidebar.
  2. Observe the top 3 podium: Gold medal 1st place, Silver 2nd place, Bronze 3rd place.
  3. Click a user to view their full profile: Level progress, earned badges, and immutable reputation ledger.

### Step 8: Administrator Control Center & Content Moderation
- **What to show**:
  1. Click **Sign Out**, then **Sign In** as **Admin Account**.
  2. Click **Admin Dashboard** in the left navigation.
  3. Review the live Recharts time-series velocity graph, platform KPI metrics, and the active moderation queue with **Dismiss**, **Remove Content**, and **Ban User** controls.
