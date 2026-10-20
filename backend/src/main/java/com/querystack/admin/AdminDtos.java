package com.querystack.admin;

import java.util.List;

public class AdminDtos {

    public static class PlatformOverviewStats {
        private long totalUsers;
        private long activeUsers;
        private long totalQuestions;
        private long totalAnswers;
        private long totalCommunities;
        private long totalTags;
        private long pendingReports;
        private long aiInquiriesTotal;
        private double answerRatePercent;
        private List<TimeSeriesPoint> activityHistory;
        private List<CategoryMetric> tagDistribution;

        public PlatformOverviewStats() {}

        public long getTotalUsers() { return totalUsers; }
        public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
        public long getActiveUsers() { return activeUsers; }
        public void setActiveUsers(long activeUsers) { this.activeUsers = activeUsers; }
        public long getTotalQuestions() { return totalQuestions; }
        public void setTotalQuestions(long totalQuestions) { this.totalQuestions = totalQuestions; }
        public long getTotalAnswers() { return totalAnswers; }
        public void setTotalAnswers(long totalAnswers) { this.totalAnswers = totalAnswers; }
        public long getTotalCommunities() { return totalCommunities; }
        public void setTotalCommunities(long totalCommunities) { this.totalCommunities = totalCommunities; }
        public long getTotalTags() { return totalTags; }
        public void setTotalTags(long totalTags) { this.totalTags = totalTags; }
        public long getPendingReports() { return pendingReports; }
        public void setPendingReports(long pendingReports) { this.pendingReports = pendingReports; }
        public long getAiInquiriesTotal() { return aiInquiriesTotal; }
        public void setAiInquiriesTotal(long aiInquiriesTotal) { this.aiInquiriesTotal = aiInquiriesTotal; }
        public double getAnswerRatePercent() { return answerRatePercent; }
        public void setAnswerRatePercent(double answerRatePercent) { this.answerRatePercent = answerRatePercent; }
        public List<TimeSeriesPoint> getActivityHistory() { return activityHistory; }
        public void setActivityHistory(List<TimeSeriesPoint> activityHistory) { this.activityHistory = activityHistory; }
        public List<CategoryMetric> getTagDistribution() { return tagDistribution; }
        public void setTagDistribution(List<CategoryMetric> tagDistribution) { this.tagDistribution = tagDistribution; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private PlatformOverviewStats s = new PlatformOverviewStats();
            public Builder totalUsers(long total) { s.setTotalUsers(total); return this; }
            public Builder activeUsers(long total) { s.setActiveUsers(total); return this; }
            public Builder totalQuestions(long total) { s.setTotalQuestions(total); return this; }
            public Builder totalAnswers(long total) { s.setTotalAnswers(total); return this; }
            public Builder totalCommunities(long total) { s.setTotalCommunities(total); return this; }
            public Builder totalTags(long total) { s.setTotalTags(total); return this; }
            public Builder pendingReports(long total) { s.setPendingReports(total); return this; }
            public Builder aiInquiriesTotal(long total) { s.setAiInquiriesTotal(total); return this; }
            public Builder answerRatePercent(double pct) { s.setAnswerRatePercent(pct); return this; }
            public Builder activityHistory(List<TimeSeriesPoint> h) { s.setActivityHistory(h); return this; }
            public Builder tagDistribution(List<CategoryMetric> d) { s.setTagDistribution(d); return this; }
            public PlatformOverviewStats build() { return s; }
        }
    }

    public static class TimeSeriesPoint {
        private String date;
        private long questions;
        private long answers;
        private long users;

        public TimeSeriesPoint() {}

        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public long getQuestions() { return questions; }
        public void setQuestions(long questions) { this.questions = questions; }
        public long getAnswers() { return answers; }
        public void setAnswers(long answers) { this.answers = answers; }
        public long getUsers() { return users; }
        public void setUsers(long users) { this.users = users; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private TimeSeriesPoint p = new TimeSeriesPoint();
            public Builder date(String date) { p.setDate(date); return this; }
            public Builder questions(long questions) { p.setQuestions(questions); return this; }
            public Builder answers(long answers) { p.setAnswers(answers); return this; }
            public Builder users(long users) { p.setUsers(users); return this; }
            public TimeSeriesPoint build() { return p; }
        }
    }

    public static class CategoryMetric {
        private String name;
        private long value;

        public CategoryMetric() {}

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public long getValue() { return value; }
        public void setValue(long value) { this.value = value; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private CategoryMetric m = new CategoryMetric();
            public Builder name(String name) { m.setName(name); return this; }
            public Builder value(long value) { m.setValue(value); return this; }
            public CategoryMetric build() { return m; }
        }
    }
}
