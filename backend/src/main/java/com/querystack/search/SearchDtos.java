package com.querystack.search;

import com.querystack.community.CommunityDtos.CommunityResponse;
import com.querystack.question.QuestionDtos.QuestionSummaryResponse;
import com.querystack.tag.TagDtos.TagResponse;
import com.querystack.user.UserDtos.UserSummaryDto;

import java.util.List;

public class SearchDtos {

    public static class SearchResultsResponse {
        private String query;
        private List<QuestionSummaryResponse> questions;
        private List<TagResponse> tags;
        private List<UserSummaryDto> users;
        private List<CommunityResponse> communities;
        private long totalMatches;

        public SearchResultsResponse() {}

        public SearchResultsResponse(String query,
                                     List<QuestionSummaryResponse> questions,
                                     List<TagResponse> tags,
                                     List<UserSummaryDto> users,
                                     List<CommunityResponse> communities,
                                     long totalMatches) {
            this.query = query;
            this.questions = questions;
            this.tags = tags;
            this.users = users;
            this.communities = communities;
            this.totalMatches = totalMatches;
        }

        public String getQuery() { return query; }
        public void setQuery(String query) { this.query = query; }
        public List<QuestionSummaryResponse> getQuestions() { return questions; }
        public void setQuestions(List<QuestionSummaryResponse> questions) { this.questions = questions; }
        public List<TagResponse> getTags() { return tags; }
        public void setTags(List<TagResponse> tags) { this.tags = tags; }
        public List<UserSummaryDto> getUsers() { return users; }
        public void setUsers(List<UserSummaryDto> users) { this.users = users; }
        public List<CommunityResponse> getCommunities() { return communities; }
        public void setCommunities(List<CommunityResponse> communities) { this.communities = communities; }
        public long getTotalMatches() { return totalMatches; }
        public void setTotalMatches(long totalMatches) { this.totalMatches = totalMatches; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private SearchResultsResponse r = new SearchResultsResponse();
            public Builder query(String q) { r.setQuery(q); return this; }
            public Builder questions(List<QuestionSummaryResponse> q) { r.setQuestions(q); return this; }
            public Builder tags(List<TagResponse> t) { r.setTags(t); return this; }
            public Builder users(List<UserSummaryDto> u) { r.setUsers(u); return this; }
            public Builder communities(List<CommunityResponse> c) { r.setCommunities(c); return this; }
            public Builder totalMatches(long total) { r.setTotalMatches(total); return this; }
            public SearchResultsResponse build() { return r; }
        }
    }
}
