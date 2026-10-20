# QueryStack Automated Testing Strategy

QueryStack enforces automated verification across both backend and frontend layers.

---

## 1. Testing Pyramid Overview

```
             / \
            /   \      E2E Verification (Playwright / Postman)
           /-----\
          /       \    Integration Tests (MockMvc, Testcontainers)
         /---------\
        /           \  Unit Tests (JUnit 5, Mockito, Vitest)
       +-------------+
```

---

## 2. Backend Automated Tests (Java 25)

The backend test suite is executed using **JUnit 5**, **Mockito**, and **Maven Surefire**:

### Running Backend Tests:
```bash
cd backend
mvn test
```

### Verified Test Suites:
1. `AuthServiceTest`:
   - `testRegisterSuccess()`: Validates password hashing, user record creation, and JWT issuance.
   - `testLoginInvalidPasswordThrowsUnauthorized()`: Validates that wrong credentials throw `UnauthorizedException`.
2. `QuestionServiceTest`:
   - `testCreateQuestion()`: Verifies entity persistence, slug creation, author linking, and tag association.
3. `VoteServiceTest`:
   - `testCastVoteNewUpvote()`: Verifies net vote increment, voter association, and ledger event dispatch.
   - `testToggleVoteCancels()`: Verifies that voting twice on the same target removes the vote and resets the count.

---

## 3. Frontend Automated Tests (React 19 & Vitest)

Frontend unit and utility tests are driven by **Vitest**:

### Running Frontend Tests:
```bash
cd frontend
npm test
```

### Verified Test Suites:
1. `src/tests/utils.test.ts`:
   - Number compact formatting (`1420 -> 1.4k`, `1000000 -> 1M`).
   - Safe relative time calculation (`just now`, `2m ago`, `1h ago`).
   - Tailwind utility merge resolution (`cn()`).
