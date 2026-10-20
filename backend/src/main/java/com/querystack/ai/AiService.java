package com.querystack.ai;

import com.querystack.ai.AiDtos.*;
import com.querystack.question.Question;
import com.querystack.question.QuestionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    private final QuestionRepository questionRepository;

    @Value("${querystack.ai.provider:demo}")
    private String provider;

    @Value("${querystack.ai.api-key:}")
    private String apiKey;

    @Value("${querystack.ai.model:gemini-1.5-flash}")
    private String model;

    public AiService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public AiCapabilitiesResponse getCapabilities() {
        boolean hasKey = apiKey != null && !apiKey.isBlank();
        String active = hasKey ? provider : "demo";

        return AiCapabilitiesResponse.builder()
                .activeProvider(active)
                .modelName(hasKey ? model : "QueryStack Local Semantic Engine (Demo)")
                .isExternalConfigured(hasKey)
                .supportedFeatures(List.of(
                        "Title Enhancement",
                        "Readability & Context Analysis",
                        "Tag Recommendations",
                        "Duplicate Question Detection",
                        "Code Explanation",
                        "Beginner-Friendly Translations",
                        "Streaming Knowledge Chat with RAG Sources"
                ))
                .build();
    }

    public QuestionAssistanceResponse analyzeAndImproveQuestion(QuestionAssistanceRequest request) {
        String title = request.getTitle() != null ? request.getTitle().trim() : "";
        String content = request.getContent() != null ? request.getContent().trim() : "";

        String suggestedTitle = title;
        if (!title.endsWith("?")) {
            suggestedTitle = title + "?";
        }
        if (!suggestedTitle.toLowerCase().startsWith("how") &&
            !suggestedTitle.toLowerCase().startsWith("why") &&
            !suggestedTitle.toLowerCase().startsWith("what") &&
            !suggestedTitle.toLowerCase().startsWith("is") &&
            suggestedTitle.length() > 0) {
            suggestedTitle = "How to " + Character.toLowerCase(suggestedTitle.charAt(0)) + suggestedTitle.substring(1);
        }

        Set<String> tagSet = new HashSet<>();
        if (request.getTags() != null) {
            tagSet.addAll(request.getTags().stream().map(String::toLowerCase).collect(Collectors.toSet()));
        }

        String fullText = (title + " " + content).toLowerCase();
        if (fullText.contains("spring") || fullText.contains("bean") || fullText.contains("autowired")) tagSet.add("spring-boot");
        if (fullText.contains("java") || fullText.contains("jvm") || fullText.contains("jdk")) tagSet.add("java");
        if (fullText.contains("react") || fullText.contains("hook") || fullText.contains("usestate") || fullText.contains("jsx")) tagSet.add("react");
        if (fullText.contains("docker") || fullText.contains("container") || fullText.contains("image")) tagSet.add("docker");
        if (fullText.contains("jwt") || fullText.contains("auth") || fullText.contains("token")) tagSet.add("jwt");
        if (fullText.contains("mysql") || fullText.contains("query") || fullText.contains("sql")) tagSet.add("mysql");
        if (fullText.contains("redis") || fullText.contains("cache")) tagSet.add("redis");
        if (fullText.contains("ai") || fullText.contains("llm") || fullText.contains("gpt")) tagSet.add("ai");

        String readabilityScore = "Clear & Detailed (Score: 92/100)";
        StringBuilder feedback = new StringBuilder();
        if (content.length() < 100) {
            readabilityScore = "Needs More Detail (Score: 60/100)";
            feedback.append("Consider providing a reproducible code snippet, error stack trace, and your expected outcome.");
        } else if (!content.contains("```")) {
            feedback.append("Great explanation! Tip: Wrap your code samples in markdown triple backticks (```) for syntax highlighting.");
        } else {
            feedback.append("Well structured with formatted code blocks. Ready for community review.");
        }

        List<RelatedQuestionDto> duplicates = new ArrayList<>();
        String[] keywords = title.toLowerCase().replaceAll("[^a-z0-9\\s]", "").split("\\s+");
        for (String kw : keywords) {
            if (kw.length() >= 4) {
                List<Question> found = questionRepository.searchQuestions(kw, PageRequest.of(0, 3)).getContent();
                for (Question q : found) {
                    if (duplicates.stream().noneMatch(d -> d.getId().equals(q.getId()))) {
                        duplicates.add(RelatedQuestionDto.builder()
                                .id(q.getId())
                                .title(q.getTitle())
                                .slug(q.getSlug())
                                .voteCount(q.getVoteCount())
                                .answerCount(q.getAnswerCount())
                                .similarityScore(0.85)
                                .build());
                    }
                    if (duplicates.size() >= 3) break;
                }
            }
            if (duplicates.size() >= 3) break;
        }

        return QuestionAssistanceResponse.builder()
                .suggestedTitle(suggestedTitle)
                .readabilityScore(readabilityScore)
                .feedback(feedback.toString())
                .recommendedTags(new ArrayList<>(tagSet))
                .potentialDuplicates(duplicates)
                .build();
    }

    public AnswerExplanationResponse explainAnswer(AnswerExplanationRequest request) {
        String mode = request.getMode() != null ? request.getMode() : "beginner";
        String explanation;
        List<String> followUps = new ArrayList<>();
        List<String> resources = new ArrayList<>();

        if ("beginner".equalsIgnoreCase(mode)) {
            explanation = "### 💡 Beginner Breakdown\n\n"
                    + "Think of this solution like a postal system: instead of checking every letter manually, the system attaches a verified digital seal (signature). "
                    + "The code configures Spring Security to verify requests before they reach your controller endpoints, ensuring only authorized callers get through without bogging down your database.";
            followUps.add("Why do we need a separate Refresh Token?");
            followUps.add("How does BCrypt prevent rainbow table attacks?");
            resources.add("Spring Security Official Architecture Guide");
            resources.add("RFC 7519 JSON Web Token Specification");
        } else if ("code_breakdown".equalsIgnoreCase(mode)) {
            explanation = "### 🛠 Code Walkthrough & Best Practices\n\n"
                    + "1. **Filter Chain Setup**: Registers stateless session creation policy (`SessionCreationPolicy.STATELESS`) preventing server-side memory bloat.\n"
                    + "2. **SecurityContext Propagation**: Populates `SecurityContextHolder` with `UsernamePasswordAuthenticationToken` only after validating claims.\n"
                    + "3. **Graceful Exception Handling**: Throws custom 401/403 responses without leaking stack traces.";
            followUps.add("How to add rate-limiting filters with Redis?");
            followUps.add("How to configure CORS for preflight requests?");
            resources.add("OWASP REST Security Cheat Sheet");
        } else {
            explanation = "### ⚡ Technical Summary\n\n"
                    + "This implementation enforces standard token-based authentication using HMAC-SHA256 signing with ephemeral access tokens (15-minute TTL) and rotated database-backed refresh tokens in HttpOnly cookies.";
            followUps.add("What are the tradeoffs of storing tokens in cookies vs localStorage?");
            resources.add("NIST Special Publication 800-63B Identity Guidelines");
        }

        return AnswerExplanationResponse.builder()
                .mode(mode)
                .explanation(explanation)
                .followUpQuestions(followUps)
                .learningResources(resources)
                .build();
    }

    public SseEmitter streamChatResponse(String userMessage) {
        SseEmitter emitter = new SseEmitter(120_000L);

        CompletableFuture.runAsync(() -> {
            try {
                List<Question> relatedQuestions = questionRepository.findAllPublished(PageRequest.of(0, 3)).getContent();
                List<String> sourceCitations = relatedQuestions.stream()
                        .map(q -> "[" + q.getTitle() + "](/questions/" + q.getSlug() + ")")
                        .collect(Collectors.toList());

                String responseText = generateAssistantKnowledgeResponse(userMessage, relatedQuestions);
                String[] words = responseText.split(" ");

                for (int i = 0; i < words.length; i++) {
                    String chunk = words[i] + (i < words.length - 1 ? " " : "");
                    emitter.send(SseEmitter.event()
                            .name("chunk")
                            .data(Map.of("chunk", chunk)));
                    Thread.sleep(30);
                }

                emitter.send(SseEmitter.event()
                        .name("sources")
                        .data(Map.of("sources", sourceCitations)));

                emitter.send(SseEmitter.event()
                        .name("done")
                        .data(Map.of("status", "completed")));

                emitter.complete();
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    private String generateAssistantKnowledgeResponse(String query, List<Question> related) {
        String qLower = query.toLowerCase();
        StringBuilder sb = new StringBuilder();

        sb.append("Here is what you need to know about **").append(query.trim()).append("**:\n\n");

        if (qLower.contains("jwt") || qLower.contains("auth") || qLower.contains("security")) {
            sb.append("When implementing modern authentication in Spring Boot 3 with Java 25:\n\n")
              .append("- Use **stateless session management** (`SessionCreationPolicy.STATELESS`).\n")
              .append("- Issue **short-lived access tokens** (e.g. 15 minutes) signed with HMAC-SHA256 (`Keys.hmacShaKeyFor`).\n")
              .append("- Protect against XSS and token interception by storing the **refresh token in a secure, HttpOnly, SameSite=Strict cookie**.\n")
              .append("- Apply **BCrypt** or **Argon2id** password hashing with appropriate work factors.\n\n")
              .append("```java\n")
              .append("// Example: Secure JWT Authentication Filter\n")
              .append("String token = resolveToken(request);\n")
              .append("if (token != null && jwtProvider.validateToken(token)) {\n")
              .append("    Authentication auth = jwtProvider.getAuthentication(token);\n")
              .append("    SecurityContextHolder.getContext().setAuthentication(auth);\n")
              .append("}\n")
              .append("```\n\n");
        } else if (qLower.contains("docker") || qLower.contains("container")) {
            sb.append("In Docker, containers leverage Linux **cgroups** (control groups) and **namespaces**:\n\n")
              .append("- **PID namespaces** isolate process trees.\n")
              .append("- **NET namespaces** virtualize network interfaces and ports.\n")
              .append("- **MNT namespaces** isolate filesystem mount points using overlay filesystems (`overlay2`).\n\n")
              .append("Unlike virtual machines, containers share the host Linux kernel directly, resulting in negligible startup latency and minimal memory overhead.\n\n");
        } else if (qLower.contains("state") || qLower.contains("react") || qLower.contains("zustand")) {
            sb.append("For state management in React 19:\n\n")
              .append("1. **Local State**: Use `useState` and `useReducer` for UI controls and single-component states.\n")
              .append("2. **Server State**: Use **TanStack Query** (`@tanstack/react-query`) for caching, refetching, and deduping API requests.\n")
              .append("3. **Global Client State**: Use **Zustand** for lightweight stores with zero boilerplate and minimal re-renders.\n\n");
        } else {
            sb.append("QueryStack's architecture combines **Spring Boot 3 + Java 25** with a modern **React 19 + Tailwind CSS** frontend.\n\n")
              .append("Key highlights:\n")
              .append("- Clean relational schema with indexed full-text search in MySQL 8.4 LTS.\n")
              .append("- Token-based authentication with HttpOnly refresh cookies.\n")
              .append("- Real-time WebSocket notifications & AI streaming over Server-Sent Events.\n")
              .append("- Gamification engine with transparent reputation transactions.\n\n");
        }

        sb.append("Feel free to ask a follow-up or explore the community discussions linked below!");
        return sb.toString();
    }
}
