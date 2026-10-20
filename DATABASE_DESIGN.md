# QueryStack Database Architecture & Schema Design

QueryStack uses **MySQL 8.4 LTS** as its primary ACID-compliant relational datastore, combined with **Flyway** for database versioning and migration automation.

---

## 1. Relational Entity-Relationship Diagram (ERD)

```mermaid
erDiagram
    USERS ||--o{ QUESTIONS : authors
    USERS ||--o{ ANSWERS : writes
    USERS ||--o{ COMMENTS : posts
    USERS ||--o{ VOTES : casts
    USERS ||--o{ BOOKMARKS : saves
    USERS ||--o{ USER_BADGES : earns
    USERS ||--o{ REPUTATION_TRANSACTIONS : logs
    COMMUNITIES ||--o{ QUESTIONS : groups
    COMMUNITIES ||--o{ COMMUNITY_MEMBERS : includes
    QUESTIONS ||--o{ ANSWERS : receives
    QUESTIONS ||--o{ QUESTION_TAGS : labeled_with
    TAGS ||--o{ QUESTION_TAGS : includes
    BADGES ||--o{ USER_BADGES : contains
    ANSWERS ||--o{ COMMENTS : discusses
```

---

## 2. Table Specifications & Constraints

### 2.1 `users`
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `BIGINT` | `PK`, `AUTO_INCREMENT` | Unique user identity |
| `username` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | Unique user handle |
| `email` | `VARCHAR(150)` | `NOT NULL`, `UNIQUE` | Contact email |
| `password_hash`| `VARCHAR(255)` | `NOT NULL` | BCrypt/Argon2 hashed password |
| `display_name` | `VARCHAR(100)` | `NOT NULL` | Friendly name |
| `reputation` | `INT` | `DEFAULT 0` | Total accumulated reputation points |
| `level` | `INT` | `DEFAULT 1` | Gamification level (1-50) |
| `role` | `VARCHAR(20)` | `DEFAULT 'USER'` | `USER`, `MODERATOR`, or `ADMIN` |
| `is_banned` | `BOOLEAN` | `DEFAULT FALSE` | Moderation suspension flag |

### 2.2 `questions`
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `BIGINT` | `PK`, `AUTO_INCREMENT` | Question ID |
| `title` | `VARCHAR(300)` | `NOT NULL` | Question headline |
| `slug` | `VARCHAR(350)` | `NOT NULL`, `UNIQUE` | SEO-friendly URL slug |
| `content` | `LONGTEXT` | `NOT NULL` | Markdown formatted problem text |
| `author_id` | `BIGINT` | `FK -> users(id)` | Author reference |
| `community_id` | `BIGINT` | `FK -> communities(id)` | Optional community grouping |
| `accepted_answer_id` | `BIGINT` | `FK -> answers(id)` | Verified solution ID |
| `status` | `VARCHAR(20)` | `DEFAULT 'OPEN'` | `OPEN`, `RESOLVED`, `CLOSED` |
| `vote_count` | `INT` | `DEFAULT 0` | Net upvotes minus downvotes |
| `answer_count` | `INT` | `DEFAULT 0` | Total submitted answers |
| `view_count` | `INT` | `DEFAULT 0` | Total page views |

### 2.3 `answers`
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `BIGINT` | `PK`, `AUTO_INCREMENT` | Answer ID |
| `question_id` | `BIGINT` | `FK -> questions(id)` | Target question |
| `author_id` | `BIGINT` | `FK -> users(id)` | Answer author |
| `content` | `LONGTEXT` | `NOT NULL` | Markdown formatted solution text |
| `is_accepted` | `BOOLEAN` | `DEFAULT FALSE` | Set to true when author verifies solution |
| `vote_count` | `INT` | `DEFAULT 0` | Net upvotes |

### 2.4 `votes`
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `BIGINT` | `PK`, `AUTO_INCREMENT` | Vote record ID |
| `user_id` | `BIGINT` | `FK -> users(id)` | Voter |
| `target_type` | `VARCHAR(20)` | `NOT NULL` | `QUESTION` or `ANSWER` |
| `target_id` | `BIGINT` | `NOT NULL` | ID of target entity |
| `vote_type` | `SMALLINT` | `NOT NULL` | `+1` (upvote) or `-1` (downvote) |

*Unique Constraint*: `UNIQUE (user_id, target_type, target_id)` prevents double voting.

### 2.5 `reputation_transactions`
| Column | Type | Constraints | Description |
|---|---|---|---|
| `id` | `BIGINT` | `PK`, `AUTO_INCREMENT` | Ledger ID |
| `user_id` | `BIGINT` | `FK -> users(id)` | Affected user |
| `amount` | `INT` | `NOT NULL` | E.g. `+10` (upvote), `+25` (accepted) |
| `reason` | `VARCHAR(255)` | `NOT NULL` | Human-readable audit text |
| `created_at` | `DATETIME(6)` | `NOT NULL` | UTC timestamp |

---

## 3. Flyway Migration Strategy

Database versioning is managed under `src/main/resources/db/migration/`:
- `V1__init_schema.sql`: Establishes all 17 tables, foreign keys, and indexes.
- `V2__initial_badges_tags.sql`: Seeds the 10 platform achievement badges and 50 technology tags.

Automatic baseline execution runs on Spring Boot startup:
```yaml
spring:
  flyway:
    enabled: true
    baseline-on-migrate: true
    locations: classpath:db/migration
```
