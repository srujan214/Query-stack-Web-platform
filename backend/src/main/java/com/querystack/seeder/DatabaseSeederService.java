package com.querystack.seeder;

import com.querystack.answer.Answer;
import com.querystack.answer.AnswerRepository;
import com.querystack.comment.Comment;
import com.querystack.comment.CommentRepository;
import com.querystack.community.Community;
import com.querystack.community.CommunityMember;
import com.querystack.community.CommunityMemberRepository;
import com.querystack.community.CommunityRepository;
import com.querystack.notification.Notification;
import com.querystack.notification.NotificationRepository;
import com.querystack.question.Question;
import com.querystack.question.QuestionRepository;
import com.querystack.reputation.*;
import com.querystack.tag.Tag;
import com.querystack.tag.TagRepository;
import com.querystack.user.User;
import com.querystack.user.UserRepository;
import com.querystack.vote.Vote;
import com.querystack.vote.VoteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Component
@Order(1)
public class DatabaseSeederService implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeederService.class);

    private final UserRepository userRepository;
    private final TagRepository tagRepository;
    private final CommunityRepository communityRepository;
    private final CommunityMemberRepository memberRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final CommentRepository commentRepository;
    private final VoteRepository voteRepository;
    private final BadgeRepository badgeRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final ReputationTransactionRepository repTxRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseSeederService(UserRepository userRepository,
                                 TagRepository tagRepository,
                                 CommunityRepository communityRepository,
                                 CommunityMemberRepository memberRepository,
                                 QuestionRepository questionRepository,
                                 AnswerRepository answerRepository,
                                 CommentRepository commentRepository,
                                 VoteRepository voteRepository,
                                 BadgeRepository badgeRepository,
                                 UserBadgeRepository userBadgeRepository,
                                 ReputationTransactionRepository repTxRepository,
                                 NotificationRepository notificationRepository,
                                 PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tagRepository = tagRepository;
        this.communityRepository = communityRepository;
        this.memberRepository = memberRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.commentRepository = commentRepository;
        this.voteRepository = voteRepository;
        this.badgeRepository = badgeRepository;
        this.userBadgeRepository = userBadgeRepository;
        this.repTxRepository = repTxRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() >= 30) {
            log.info("Database already seeded with demo data ({} users found). Skipping seeding.", userRepository.count());
            return;
        }

        log.info("Starting comprehensive QueryStack demo data generation...");
        long startTime = System.currentTimeMillis();

        String commonPasswordHash = passwordEncoder.encode("Password123!");

        List<User> users = seedUsers(commonPasswordHash);
        Map<String, Tag> tagMap = getOrCreateTags();
        List<Community> communities = seedCommunities(users);
        seedBadgesAndAwards(users);
        seedQuestionsAndAnswers(users, communities, tagMap);

        long elapsed = System.currentTimeMillis() - startTime;
        log.info("QueryStack demo data seeding completed in {} ms!", elapsed);
    }

    private List<User> seedUsers(String passwordHash) {
        String[][] userData = {
                {"srujan", "srujan@querystack.io", "Srujan", "ROLE_USER", "2450", "12", "560", "Building full-stack AI tools with Java 25 and React."},
                {"admin", "admin@querystack.io", "Admin Administrator", "ROLE_ADMIN", "3500", "18", "1200", "Platform Administrator and Lead Architect."},
                {"mod_alex", "alex@querystack.io", "Alex Vance", "ROLE_MODERATOR", "1850", "10", "420", "QueryStack Community Moderator. Clean discussions first."},
                {"dev_king", "devking@querystack.io", "David Kim", "ROLE_USER", "1800", "9", "310", "Spring Boot core contributor and distributed systems fanatic."},
                {"tech_girl", "techgirl@querystack.io", "Elena Rostova", "ROLE_USER", "850", "5", "180", "Frontend architect passionate about React 19, Vite, and WebGL."},
                {"anonymous", "anonymous@querystack.io", "Anon Contributor", "ROLE_USER", "980", "6", "230", "Deep-diver into operating systems and Linux internals."},
                {"ai_master", "aimaster@querystack.io", "Dr. Aris Thorne", "ROLE_USER", "1500", "8", "450", "AI Researcher specializing in vector search and multi-agent systems."},
                {"coder_boy", "coderboy@querystack.io", "Marcus Chen", "ROLE_USER", "720", "4", "150", "Database administrator & MySQL indexing optimizer."},
                {"yash_tech", "yash@querystack.io", "Yash Sharma", "ROLE_USER", "2400", "12", "590", "Full-stack engineer, cloud enthusiast, and open source builder."},
                {"code_girl", "codegirl@querystack.io", "Priya Nair", "ROLE_USER", "1200", "7", "330", "Software craftswoman, TDD advocate, and clean code trainer."},
                {"sarah_connor", "sarah@querystack.io", "Sarah Connor", "ROLE_USER", "610", "4", "90", "SecOps & zero-trust application security specialist."},
                {"linus_fan", "linus@querystack.io", "Torvalds Dev", "ROLE_USER", "950", "6", "210", "C, Rust, Linux kernel hacking and systems engineering."},
                {"maya_designer", "maya@querystack.io", "Maya Lin", "ROLE_USER", "540", "3", "80", "UI/UX Designer who actually writes production CSS and animations."},
                {"vikram_r", "vikram@querystack.io", "Vikram Rao", "ROLE_USER", "430", "3", "50", "College senior building autonomous robot routing algorithms."},
                {"ananya_b", "ananya@querystack.io", "Ananya Banerjee", "ROLE_USER", "390", "2", "70", "Full stack apprentice exploring reactive microservices."},
                {"jordan_dev", "jordan@querystack.io", "Jordan Bell", "ROLE_USER", "310", "2", "30", "Docker and Kubernetes pipeline wizard."},
                {"sam_alt", "sam@querystack.io", "Sam Newman", "ROLE_USER", "880", "5", "190", "Author and practitioner of Microservice design patterns."},
                {"grace_hopper", "grace@querystack.io", "Grace H.", "ROLE_USER", "1450", "8", "380", "Compiler enthusiast and clean code mentor."},
                {"ada_lovelace", "ada@querystack.io", "Ada L.", "ROLE_USER", "1980", "10", "520", "Algorithm designer and computational math lover."},
                {"turing_alan", "alan@querystack.io", "Alan T.", "ROLE_USER", "2100", "11", "610", "Theoretical computer scientist and puzzle solver."},
                {"kevin_mitnick", "kevin@querystack.io", "Kevin M.", "ROLE_USER", "760", "5", "110", "Penetration tester and ethical security researcher."},
                {"rachel_green", "rachel@querystack.io", "Rachel Green", "ROLE_USER", "280", "2", "40", "Transitioning from QA automation to full stack dev."},
                {"ross_geller", "ross@querystack.io", "Ross Geller", "ROLE_USER", "320", "2", "60", "Data analyst researching paleontological data schemas."},
                {"chandler_bing", "chandler@querystack.io", "Chandler Bing", "ROLE_USER", "510", "3", "90", "Statistical analysis and data reconfiguration specialist."},
                {"monica_geller", "monica@querystack.io", "Monica Geller", "ROLE_USER", "820", "5", "170", "Perfectionist code reviewer and CI/CD maintainer."},
                {"joey_tribbiani", "joey@querystack.io", "Joey T.", "ROLE_USER", "190", "1", "20", "Learning JavaScript one syntax error at a time!"},
                {"phoebe_buffay", "phoebe@querystack.io", "Phoebe B.", "ROLE_USER", "340", "2", "50", "Creative web animator and indie game developer."},
                {"bruce_wayne", "bruce@querystack.io", "Bruce Wayne", "ROLE_USER", "1650", "9", "410", "Nighttime bug hunter and high-availability architect."},
                {"clark_kent", "clark@querystack.io", "Clark Kent", "ROLE_USER", "690", "4", "130", "Investigative code auditor and tech journalist."},
                {"tony_stark", "tony@querystack.io", "Tony Stark", "ROLE_USER", "2800", "14", "780", "Inventing next-generation AI hardware accelerators."}
        };

        List<User> users = new ArrayList<>();
        for (String[] data : userData) {
            String username = data[0];
            String email = data[1];
            String fullName = data[2];
            String role = data[3];
            int rep = Integer.parseInt(data[4]);
            int level = Integer.parseInt(data[5]);
            int xp = Integer.parseInt(data[6]);
            String bio = data[7];

            User user = User.builder()
                    .username(username)
                    .email(email)
                    .fullName(fullName)
                    .passwordHash(passwordHash)
                    .role(role)
                    .avatarUrl("https://api.dicebear.com/7.x/bottts/svg?seed=" + username)
                    .bio(bio)
                    .reputation(rep)
                    .level(level)
                    .xp(xp)
                    .emailVerified(true)
                    .isSuspended(false)
                    .streakCount(3 + (username.length() % 7))
                    .lastActiveAt(Instant.now().minus(username.length(), ChronoUnit.HOURS))
                    .build();

            users.add(userRepository.save(user));
        }

        return users;
    }

    private Map<String, Tag> getOrCreateTags() {
        Map<String, Tag> map = new HashMap<>();
        List<Tag> existing = tagRepository.findAll();
        for (Tag t : existing) {
            map.put(t.getName(), t);
        }

        String[] coreTagNames = {
                "spring-boot", "java", "react", "docker", "mysql", "ai", "kubernetes", "javascript",
                "typescript", "security", "jwt", "jdk-25", "state-management", "zustand", "redux",
                "frontend", "backend", "devops", "containers", "linux", "database", "performance",
                "indexing", "sql", "openai", "websocket", "chatbot", "tailwind-css", "algorithms",
                "system-design", "microservices", "redis", "clean-code", "testing", "playwright"
        };

        for (String name : coreTagNames) {
            if (!map.containsKey(name)) {
                Tag tag = Tag.builder().name(name).description("Discussions tagged with " + name).questionCount(10).build();
                map.put(name, tagRepository.save(tag));
            }
        }
        return map;
    }

    private List<Community> seedCommunities(List<User> users) {
        String[][] commsData = {
                {"java-developers", "Java Developers", "Discussions, best practices, and new language updates across the Java ecosystem.", "Code"},
                {"spring-boot", "Spring Boot", "Everything Spring: Boot, Security, Cloud, Data, and microservices.", "Layers"},
                {"react-developers", "React Developers", "Modern React 19, Server Components, Vite, Zustand, and front-end engineering.", "Atom"},
                {"artificial-intelligence", "Artificial Intelligence", "LLMs, RAG pipelines, fine-tuning, OpenAI, and agentic coding workflows.", "Sparkles"},
                {"cybersecurity", "Cybersecurity", "Zero-day vulnerability research, penetration testing, cryptography, and defense.", "Shield"},
                {"college-projects", "College Projects", "Final-year computer science capstones, portfolio showcases, and peer advice.", "GraduationCap"},
                {"career-guidance", "Career Guidance", "Resume reviews, FAANG interview preparation, and technical growth strategies.", "Briefcase"},
                {"open-source", "Open Source", "Collaborate on public repositories, maintain open tools, and contribute to OSS.", "GitFork"},
                {"devops-cloud", "DevOps & Cloud", "CI/CD pipelines, Docker, Kubernetes orchestration, and AWS/GCP deployments.", "Cloud"},
                {"system-design", "System Design", "High-scale architecture, caching patterns, event brokers, and database sharding.", "Cpu"},
                {"database-wizards", "Database Wizards", "MySQL optimization, indexing deep-dives, normalization, and ACID guarantees.", "Database"},
                {"frontend-masters", "Frontend Masters", "Tailwind CSS, design systems, WebGL shaders, accessibility, and UX delight.", "Palette"},
                {"algorithms-ds", "Algorithms & DSA", "Data structures, dynamic programming, LeetCode, and competitive coding.", "Binary"},
                {"backend-architecture", "Backend Architecture", "Clean Architecture, Domain-Driven Design, Hexagonal, and API contracts.", "Server"},
                {"linux-kernel", "Linux & Systems", "Kernel internals, bash scripting, POSIX system calls, and eBPF.", "Terminal"},
                {"python-data", "Python & Data Science", "NumPy, Pandas, PyTorch models, data visualization, and ML workflows.", "Brain"},
                {"web3-blockchain", "Web3 & Distributed Systems", "Consensus protocols, P2P networks, zero-knowledge proofs, and crypto.", "Blocks"},
                {"mobile-dev", "Mobile Development", "React Native, Flutter, Kotlin Multiplatform, and mobile UX.", "Smartphone"},
                {"qa-automation", "QA Automation", "Vitest, Playwright, Jest, Testcontainers, and end-to-end reliability.", "CheckSquare"},
                {"game-dev", "Game Development", "Unity, Unreal Engine, WebGPU, procedural generation, and game physics.", "Gamepad"}
        };

        List<Community> communities = new ArrayList<>();
        User admin = users.get(0);

        for (int i = 0; i < commsData.length; i++) {
            String slug = commsData[i][0];
            String name = commsData[i][1];
            String desc = commsData[i][2];

            Community comm = Community.builder()
                    .slug(slug)
                    .name(name)
                    .description(desc)
                    .iconUrl("https://api.dicebear.com/7.x/identicon/svg?seed=" + slug)
                    .bannerUrl("https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=1200&q=80")
                    .rules("1. Be respectful and constructive.\n2. Include code samples when asking for help.\n3. Search before posting duplicates.")
                    .creator(users.get(i % users.size()))
                    .memberCount(45 + (i * 12))
                    .questionCount(5)
                    .build();

            Community savedComm = communityRepository.save(comm);
            communities.add(savedComm);

            CommunityMember m1 = CommunityMember.builder().community(savedComm).user(savedComm.getCreator()).role("ADMIN").build();
            memberRepository.save(m1);

            if (!savedComm.getCreator().getId().equals(admin.getId())) {
                CommunityMember m2 = CommunityMember.builder().community(savedComm).user(admin).role("MEMBER").build();
                memberRepository.save(m2);
            }
        }

        return communities;
    }

    private void seedBadgesAndAwards(List<User> users) {
        List<Badge> allBadges = badgeRepository.findAll();
        if (allBadges.isEmpty()) return;

        for (int i = 0; i < Math.min(users.size(), 10); i++) {
            User user = users.get(i);
            for (int b = 0; b < Math.min(allBadges.size(), 3 + (i % 4)); b++) {
                Badge badge = allBadges.get(b);
                if (!userBadgeRepository.existsByUserIdAndBadgeId(user.getId(), badge.getId())) {
                    UserBadge ub = UserBadge.builder().user(user).badge(badge).build();
                    userBadgeRepository.save(ub);
                }
            }
        }
    }

    private void seedQuestionsAndAnswers(List<User> users, List<Community> communities, Map<String, Tag> tagMap) {
        Object[][] questionsData = {
                {
                        "How to implement JWT authentication in Spring Boot 3 with JDK 25?",
                        "how-to-implement-jwt-authentication-in-spring-boot-3-with-jdk-25",
                        "I'm building a secure REST API with Spring Boot 3.4 and Java 25. What is the modern, non-deprecated way to configure stateless JWT authentication with Spring Security 6?\n\nSpecifically:\n1. How should the `SecurityFilterChain` bean be declared?\n2. What is the recommended way to handle refresh tokens without storing them in localStorage?\n\nHere is what my initial configuration looks like:\n\n```java\n@Bean\npublic SecurityFilterChain filterChain(HttpSecurity http) throws Exception {\n    http\n        .csrf(csrf -> csrf.disable())\n        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));\n    return http.build();\n}\n```\n\nHow do I inject the JWT authentication filter cleanly in JDK 25?",
                        users.get(3),
                        communities.get(1),
                        List.of("spring-boot", "security", "jwt", "java", "jdk-25"),
                        234, 48, 1420,
                        "Use `addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)` and store refresh tokens in HttpOnly SameSite=Strict cookies."
                },
                {
                        "Best practices for state management in React 19?",
                        "best-practices-for-state-management-in-react-19",
                        "I'm building a complex dashboard and confused between `useState`, `useReducer`, Zustand, and Redux Toolkit. What's the best approach for modern large-scale applications?\n\nIn React 19 with Server Actions and `useActionState`, when do we still need client-side global stores? Should we prefer TanStack Query for server state and Zustand for lightweight UI state?",
                        users.get(4),
                        communities.get(2),
                        List.of("react", "frontend", "state-management", "zustand", "redux"),
                        187, 32, 1150,
                        "Separate Server State from Client State: Use TanStack Query for server data caching and Zustand for local UI preferences."
                },
                {
                        "How does Docker actually work under the hood?",
                        "how-does-docker-actually-work-under-the-hood",
                        "Can someone explain the low-level Linux architecture of containers and how they are fundamentally different from Virtual Machines?\n\nAlso, how does Docker compose mount filesystems and allocate virtual network namespaces?",
                        users.get(5),
                        communities.get(8),
                        List.of("docker", "devops", "containers", "linux"),
                        156, 27, 980,
                        "Docker uses Linux kernel features: Namespaces for process isolation, Cgroups for resource allocation, and OverlayFS for layered storage."
                },
                {
                        "Integrating AI in a Spring Boot application (Real-time chatbot)",
                        "integrating-ai-in-a-spring-boot-application-real-time-chatbot",
                        "I want to add an AI chatbot to my application using OpenAI or Gemini. How can I do this efficiently with Spring Boot and WebSocket or Server-Sent Events (SSE) for real-time streaming responses?\n\nCan someone share an architectural diagram or code pattern showing how the SSE emitter streams tokens asynchronously?",
                        users.get(6),
                        communities.get(3),
                        List.of("spring-boot", "ai", "openai", "websocket", "chatbot"),
                        142, 21, 890,
                        "Use `SseEmitter` in Spring Web combined with `CompletableFuture.runAsync()` to stream token chunks asynchronously."
                },
                {
                        "Why is my MySQL query slow even with an index?",
                        "why-is-my-mysql-query-slow-even-with-an-index",
                        "I have an index on the `user_id` and `created_at` column but the query is still taking 5+ seconds on a table with 2 million rows. How can I analyze and optimize it using `EXPLAIN ANALYZE`?\n\nQuery:\n```sql\nSELECT * FROM orders WHERE user_id = 42 ORDER BY created_at DESC LIMIT 20;\n```\nWhy might MySQL choose a full table scan or filesort here?",
                        users.get(7),
                        communities.get(10),
                        List.of("mysql", "database", "performance", "indexing", "sql"),
                        98, 19, 740,
                        "Check your composite index column ordering. A composite index `(user_id, created_at)` avoids filesort completely."
                }
        };

        String[][] questionTemplates = {
                {"How to prevent N+1 queries in Spring Data JPA?", "spring-data-jpa-n-plus-1-prevention", "When fetching entities with `@ManyToOne` or `@OneToMany` relationships, Hibernate generates hundreds of queries. What are the pros and cons of `JOIN FETCH` vs `@EntityGraph`?", "spring-boot,java,database,performance"},
                {"Virtual Threads in Java 25: When should you NOT use them?", "virtual-threads-java-25-anti-patterns", "Project Loom virtual threads offer lightweight concurrency, but what happens during thread-local pinning with `synchronized` blocks? How to migrate safely?", "java,jdk-25,performance,backend"},
                {"How to implement Redis distributed locking in microservices?", "redis-distributed-locking-patterns", "What is the correct Redlock pattern implementation to prevent race conditions during distributed transaction rollbacks?", "redis,microservices,system-design,backend"},
                {"Configuring CORS and CSRF in modern Single Page Applications (SPAs)", "cors-csrf-configuration-spa", "Why do modern React SPAs with HttpOnly SameSite=Strict cookies have different CSRF requirements than legacy server-rendered MVC apps?", "security,web-security,react,spring-boot"},
                {"Designing a scalable Notification System like QueryStack", "designing-scalable-notification-system", "How should we design a real-time notification service handling WebSocket reconnections, missed message playback, and unread counts?", "system-design,architecture,websocket,redis"},
                {"Deep dive: How Java Garbage Collectors (ZGC vs G1) handle 100GB heaps", "zgc-vs-g1-garbage-collection-heap", "What are the latency tradeoffs between Generational ZGC in JDK 21+ and G1GC under heavy write workloads?", "java,jdk-25,performance"},
                {"How does Vector Similarity Search work in RAG architectures?", "vector-similarity-search-rag-explained", "How do HNSW (Hierarchical Navigable Small World) graphs compare with cosine distance indexing for 1536-dimensional embeddings?", "ai,rag,vector-search,algorithms"},
                {"Writing robust E2E tests with Playwright and Vitest", "robust-e2e-testing-playwright-vitest", "How to isolate test databases and authenticate automated test runners using stored cookies rather than UI form inputs?", "testing,playwright,vite,typescript"},
                {"How to structure Flyway database migrations for zero-downtime deployments", "flyway-zero-downtime-migration-patterns", "What is the expand-contract pattern for renaming database columns across running application clusters without downtime?", "database,mysql,devops,backend"},
                {"Comparing Tailwind CSS v4 vs Tailwind CSS v3: What changed?", "tailwind-css-v4-vs-v3-migration-guide", "What are the performance improvements in the new Rust-powered engine and CSS-first configuration model?", "tailwind-css,frontend,vite"}
        };

        List<Question> seededQuestions = new ArrayList<>();

        for (Object[] qData : questionsData) {
            String title = (String) qData[0];
            String slug = (String) qData[1];
            String content = (String) qData[2];
            User author = (User) qData[3];
            Community comm = (Community) qData[4];
            @SuppressWarnings("unchecked")
            List<String> tagNames = (List<String>) qData[5];
            int votes = (int) qData[6];
            int answers = (int) qData[7];
            int views = (int) qData[8];
            String acceptedAnswerSummary = (String) qData[9];

            Set<Tag> tags = new HashSet<>();
            for (String tName : tagNames) {
                if (tagMap.containsKey(tName)) {
                    tags.add(tagMap.get(tName));
                }
            }

            Question question = Question.builder()
                    .title(title)
                    .slug(slug)
                    .content(content)
                    .author(author)
                    .community(comm)
                    .status("ANSWERED")
                    .voteCount(votes)
                    .answerCount(answers)
                    .viewCount(views)
                    .isPinned(false)
                    .isDraft(false)
                    .tags(tags)
                    .createdAt(Instant.now().minus(2 + (votes % 12), ChronoUnit.HOURS))
                    .build();

            Question savedQ = questionRepository.save(question);
            seededQuestions.add(savedQ);

            Answer acceptedAnswer = Answer.builder()
                    .question(savedQ)
                    .author(users.get((author.getId().intValue() + 1) % users.size()))
                    .content("### 🚀 Verified Solution\n\n" + acceptedAnswerSummary + "\n\n```java\n// Production implementation snippet\n@Configuration\n@EnableWebSecurity\npublic class SecurityConfig {\n    // Clean declarative configuration\n}\n```\n\nHope this helps! Let me know if you run into any edge cases.")
                    .voteCount(votes / 3)
                    .isAccepted(true)
                    .isAiGenerated(false)
                    .createdAt(savedQ.getCreatedAt().plus(20, ChronoUnit.MINUTES))
                    .build();
            Answer savedAns = answerRepository.save(acceptedAnswer);
            savedQ.setAcceptedAnswerId(savedAns.getId());
            savedQ.setStatus("RESOLVED");
            questionRepository.save(savedQ);

            Answer secondAnswer = Answer.builder()
                    .question(savedQ)
                    .author(users.get((author.getId().intValue() + 2) % users.size()))
                    .content("Another important angle to consider is exception translation. Make sure you register an `AuthenticationEntryPoint` to return clean JSON error bodies instead of default HTML redirects.")
                    .voteCount(votes / 8)
                    .isAccepted(false)
                    .isAiGenerated(false)
                    .createdAt(savedQ.getCreatedAt().plus(45, ChronoUnit.MINUTES))
                    .build();
            answerRepository.save(secondAnswer);

            Comment comment = Comment.builder()
                    .author(users.get(0))
                    .question(savedQ)
                    .content("This is super clear and solved my issue, thanks for the detailed snippet!")
                    .createdAt(savedQ.getCreatedAt().plus(55, ChronoUnit.MINUTES))
                    .build();
            commentRepository.save(comment);

            for (int v = 0; v < Math.min(users.size(), 8); v++) {
                User voter = users.get(v);
                if (!voter.getId().equals(author.getId())) {
                    Vote vote = Vote.builder()
                            .user(voter)
                            .targetType("QUESTION")
                            .targetId(savedQ.getId())
                            .voteType((short) 1)
                            .build();
                    voteRepository.save(vote);
                }
            }
        }

        int currentCount = seededQuestions.size();
        int targetQuestions = 100;
        int tIdx = 0;

        while (currentCount < targetQuestions) {
            String[] t = questionTemplates[tIdx % questionTemplates.length];
            User author = users.get((currentCount * 3) % users.size());
            Community comm = communities.get((currentCount * 2) % communities.size());

            String baseTitle = t[0];
            String title = (currentCount >= questionTemplates.length)
                    ? baseTitle + " (Scenario #" + (currentCount - questionTemplates.length + 1) + ")"
                    : baseTitle;
            String slug = t[1] + "-" + currentCount;
            String content = t[2] + "\n\n```java\n// Context code\npublic void executeTask() {\n    // details\n}\n```";

            String[] tagList = t[3].split(",");
            Set<Tag> tags = new HashSet<>();
            for (String tn : tagList) {
                if (tagMap.containsKey(tn.trim())) {
                    tags.add(tagMap.get(tn.trim()));
                }
            }

            int votes = 15 + ((currentCount * 7) % 180);
            int answers = 1 + ((currentCount * 3) % 8);
            int views = 100 + ((currentCount * 23) % 900);

            Question q = Question.builder()
                    .title(title)
                    .slug(slug)
                    .content(content)
                    .author(author)
                    .community(comm)
                    .status("ANSWERED")
                    .voteCount(votes)
                    .answerCount(answers)
                    .viewCount(views)
                    .isPinned(false)
                    .isDraft(false)
                    .tags(tags)
                    .createdAt(Instant.now().minus(currentCount * 4, ChronoUnit.HOURS))
                    .build();

            Question savedQ = questionRepository.save(q);
            seededQuestions.add(savedQ);

            for (int a = 0; a < 2; a++) {
                User answerAuthor = users.get((currentCount + a + 1) % users.size());
                Answer ans = Answer.builder()
                        .question(savedQ)
                        .author(answerAuthor)
                        .content("### Recommendation\n\nIn this scenario, following the documented architectural standards yields the best performance and maintainability.\n\nMake sure to profile before and after applying the change.")
                        .voteCount(5 + ((a + currentCount) % 25))
                        .isAccepted(a == 0)
                        .isAiGenerated(false)
                        .createdAt(savedQ.getCreatedAt().plus(30 + (a * 25), ChronoUnit.MINUTES))
                        .build();

                Answer savedAns = answerRepository.save(ans);
                if (a == 0) {
                    savedQ.setAcceptedAnswerId(savedAns.getId());
                    savedQ.setStatus("RESOLVED");
                    questionRepository.save(savedQ);
                }
            }

            currentCount++;
            tIdx++;
        }

        User srujan = users.get(0);
        notificationRepository.save(Notification.builder()
                .recipient(srujan)
                .actor(users.get(3))
                .type("ANSWER_POSTED")
                .title("Rohan answered your question")
                .message("Rohan answered: 'Spring Boot JWT issue'")
                .link("/questions/how-to-implement-jwt-authentication-in-spring-boot-3-with-jdk-25")
                .isRead(false)
                .createdAt(Instant.now().minus(10, ChronoUnit.MINUTES))
                .build());

        notificationRepository.save(Notification.builder()
                .recipient(srujan)
                .actor(users.get(4))
                .type("COMMENT_POSTED")
                .title("Sneha commented on your discussion")
                .message("Sneha commented: 'React state management'")
                .link("/questions/best-practices-for-state-management-in-react-19")
                .isRead(false)
                .createdAt(Instant.now().minus(25, ChronoUnit.MINUTES))
                .build());

        notificationRepository.save(Notification.builder()
                .recipient(srujan)
                .actor(users.get(2))
                .type("VOTE_RECEIVED")
                .title("Alex upvoted your answer")
                .message("Alex Vance upvoted your answer on Docker architecture")
                .link("/questions/how-does-docker-actually-work-under-the-hood")
                .isRead(true)
                .createdAt(Instant.now().minus(60, ChronoUnit.MINUTES))
                .build());

        log.info("Successfully seeded {} questions, {} answers, and initial notifications!",
                questionRepository.count(), answerRepository.count());
    }
}
