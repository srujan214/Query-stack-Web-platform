package com.querystack.tag;

public class TagDtos {

    public static class TagResponse {
        private Long id;
        private String name;
        private String description;
        private Integer questionCount;

        public TagResponse() {}
        public TagResponse(Long id, String name, String description, Integer questionCount) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.questionCount = questionCount;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Integer getQuestionCount() { return questionCount; }
        public void setQuestionCount(Integer questionCount) { this.questionCount = questionCount; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private Long id;
            private String name;
            private String description;
            private Integer questionCount;

            public Builder id(Long id) { this.id = id; return this; }
            public Builder name(String name) { this.name = name; return this; }
            public Builder description(String description) { this.description = description; return this; }
            public Builder questionCount(Integer questionCount) { this.questionCount = questionCount; return this; }
            public TagResponse build() {
                return new TagResponse(id, name, description, questionCount);
            }
        }
    }

    public static class TagCreateRequest {
        private String name;
        private String description;

        public TagCreateRequest() {}
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }
}
