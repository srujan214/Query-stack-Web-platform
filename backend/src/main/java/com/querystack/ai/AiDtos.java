package com.querystack.ai;

import java.time.Instant;
import java.util.List;

public class AiDtos {

    public static class QuestionAssistanceRequest {
        private String title;
        private String content;
        private List<String> tags;

        public QuestionAssistanceRequest() {}
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public List<String> getTags() { return tags; }
        public void setTags(List<String> tags) { this.tags = tags; }
    }

    public static class QuestionAssistanceResponse {
        private String suggestedTitle;
        private String readabilityScore;
        private String feedback;
        private List<String> recommendedTags;
        private List<RelatedQuestionDto> potentialDuplicates;

        public QuestionAssistanceResponse() {}

        public String getSuggestedTitle() { return suggestedTitle; }
        public void setSuggestedTitle(String suggestedTitle) { this.suggestedTitle = suggestedTitle; }
        public String getReadabilityScore() { return readabilityScore; }
        public void setReadabilityScore(String readabilityScore) { this.readabilityScore = readabilityScore; }
        public String getFeedback() { return feedback; }
        public void setFeedback(String feedback) { this.feedback = feedback; }
        public List<String> getRecommendedTags() { return recommendedTags; }
        public void setRecommendedTags(List<String> recommendedTags) { this.recommendedTags = recommendedTags; }
        public List<RelatedQuestionDto> getPotentialDuplicates() { return potentialDuplicates; }
        public void setPotentialDuplicates(List<RelatedQuestionDto> potentialDuplicates) { this.potentialDuplicates = potentialDuplicates; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private QuestionAssistanceResponse r = new QuestionAssistanceResponse();
            public Builder suggestedTitle(String title) { r.setSuggestedTitle(title); return this; }
            public Builder readabilityScore(String score) { r.setReadabilityScore(score); return this; }
            public Builder feedback(String feedback) { r.setFeedback(feedback); return this; }
            public Builder recommendedTags(List<String> tags) { r.setRecommendedTags(tags); return this; }
            public Builder potentialDuplicates(List<RelatedQuestionDto> dups) { r.setPotentialDuplicates(dups); return this; }
            public QuestionAssistanceResponse build() { return r; }
        }
    }

    public static class RelatedQuestionDto {
        private Long id;
        private String title;
        private String slug;
        private int voteCount;
        private int answerCount;
        private double similarityScore;

        public RelatedQuestionDto() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getSlug() { return slug; }
        public void setSlug(String slug) { this.slug = slug; }
        public int getVoteCount() { return voteCount; }
        public void setVoteCount(int voteCount) { this.voteCount = voteCount; }
        public int getAnswerCount() { return answerCount; }
        public void setAnswerCount(int answerCount) { this.answerCount = answerCount; }
        public double getSimilarityScore() { return similarityScore; }
        public void setSimilarityScore(double similarityScore) { this.similarityScore = similarityScore; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private RelatedQuestionDto d = new RelatedQuestionDto();
            public Builder id(Long id) { d.setId(id); return this; }
            public Builder title(String title) { d.setTitle(title); return this; }
            public Builder slug(String slug) { d.setSlug(slug); return this; }
            public Builder voteCount(int count) { d.setVoteCount(count); return this; }
            public Builder answerCount(int count) { d.setAnswerCount(count); return this; }
            public Builder similarityScore(double score) { d.setSimilarityScore(score); return this; }
            public RelatedQuestionDto build() { return d; }
        }
    }

    public static class AnswerExplanationRequest {
        private String questionTitle;
        private String answerContent;
        private String mode;

        public AnswerExplanationRequest() {}
        public String getQuestionTitle() { return questionTitle; }
        public void setQuestionTitle(String questionTitle) { this.questionTitle = questionTitle; }
        public String getAnswerContent() { return answerContent; }
        public void setAnswerContent(String answerContent) { this.answerContent = answerContent; }
        public String getMode() { return mode; }
        public void setMode(String mode) { this.mode = mode; }
    }

    public static class AnswerExplanationResponse {
        private String mode;
        private String explanation;
        private List<String> followUpQuestions;
        private List<String> learningResources;

        public AnswerExplanationResponse() {}

        public String getMode() { return mode; }
        public void setMode(String mode) { this.mode = mode; }
        public String getExplanation() { return explanation; }
        public void setExplanation(String explanation) { this.explanation = explanation; }
        public List<String> getFollowUpQuestions() { return followUpQuestions; }
        public void setFollowUpQuestions(List<String> followUpQuestions) { this.followUpQuestions = followUpQuestions; }
        public List<String> getLearningResources() { return learningResources; }
        public void setLearningResources(List<String> learningResources) { this.learningResources = learningResources; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private AnswerExplanationResponse r = new AnswerExplanationResponse();
            public Builder mode(String mode) { r.setMode(mode); return this; }
            public Builder explanation(String exp) { r.setExplanation(exp); return this; }
            public Builder followUpQuestions(List<String> f) { r.setFollowUpQuestions(f); return this; }
            public Builder learningResources(List<String> res) { r.setLearningResources(res); return this; }
            public AnswerExplanationResponse build() { return r; }
        }
    }

    public static class ChatMessageRequest {
        private Long conversationId;
        private String message;

        public ChatMessageRequest() {}
        public Long getConversationId() { return conversationId; }
        public void setConversationId(Long conversationId) { this.conversationId = conversationId; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }

    public static class ChatMessageResponse {
        private Long conversationId;
        private String role;
        private String content;
        private List<String> sources;
        private Instant createdAt;

        public ChatMessageResponse() {}

        public Long getConversationId() { return conversationId; }
        public void setConversationId(Long conversationId) { this.conversationId = conversationId; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public List<String> getSources() { return sources; }
        public void setSources(List<String> sources) { this.sources = sources; }
        public Instant getCreatedAt() { return createdAt; }
        public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private ChatMessageResponse r = new ChatMessageResponse();
            public Builder conversationId(Long id) { r.setConversationId(id); return this; }
            public Builder role(String role) { r.setRole(role); return this; }
            public Builder content(String content) { r.setContent(content); return this; }
            public Builder sources(List<String> sources) { r.setSources(sources); return this; }
            public Builder createdAt(Instant createdAt) { r.setCreatedAt(createdAt); return this; }
            public ChatMessageResponse build() { return r; }
        }
    }

    public static class AiCapabilitiesResponse {
        private String activeProvider;
        private String modelName;
        private boolean isExternalConfigured;
        private List<String> supportedFeatures;

        public AiCapabilitiesResponse() {}

        public String getActiveProvider() { return activeProvider; }
        public void setActiveProvider(String activeProvider) { this.activeProvider = activeProvider; }
        public String getModelName() { return modelName; }
        public void setModelName(String modelName) { this.modelName = modelName; }
        public boolean isExternalConfigured() { return isExternalConfigured; }
        public void setExternalConfigured(boolean externalConfigured) { isExternalConfigured = externalConfigured; }
        public List<String> getSupportedFeatures() { return supportedFeatures; }
        public void setSupportedFeatures(List<String> supportedFeatures) { this.supportedFeatures = supportedFeatures; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private AiCapabilitiesResponse r = new AiCapabilitiesResponse();
            public Builder activeProvider(String p) { r.setActiveProvider(p); return this; }
            public Builder modelName(String m) { r.setModelName(m); return this; }
            public Builder isExternalConfigured(boolean c) { r.setExternalConfigured(c); return this; }
            public Builder supportedFeatures(List<String> f) { r.setSupportedFeatures(f); return this; }
            public AiCapabilitiesResponse build() { return r; }
        }
    }
}
