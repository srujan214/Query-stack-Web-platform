// Core TypeScript Definitions for QueryStack

export type UserRole = 'USER' | 'MODERATOR' | 'ADMIN';
export type QuestionStatus = 'OPEN' | 'ANSWERED' | 'RESOLVED' | 'CLOSED' | 'DUPLICATE';
export type TargetType = 'QUESTION' | 'ANSWER' | 'COMMENT';
export type ReportStatus = 'PENDING' | 'RESOLVED' | 'DISMISSED';

export interface UserSummary {
  id: number;
  username: string;
  displayName: string;
  avatarUrl?: string;
  reputation: number;
  level: number;
  role: UserRole;
  isBanned?: boolean;
}

export interface UserProfile extends UserSummary {
  email: string;
  bio?: string;
  xp: number;
  nextLevelXp: number;
  questionsCount: number;
  answersCount: number;
  acceptedAnswersCount: number;
  emailVerified: boolean;
  createdAt: string;
  badges: UserBadgeItem[];
}

export interface BadgeItem {
  id: number;
  name: string;
  description: string;
  icon: string;
  category: string;
  xpValue: number;
}

export interface UserBadgeItem {
  id: number;
  name: string;
  description: string;
  icon: string;
  category: string;
  earnedAt: string;
}

export interface TagItem {
  id: number;
  name: string;
  description?: string;
  questionCount: number;
  isOfficial?: boolean;
}

export interface CommunitySummary {
  id: number;
  name: string;
  slug: string;
  description: string;
  iconUrl?: string;
  bannerUrl?: string;
  memberCount: number;
  questionCount: number;
  isMember?: boolean;
  createdAt?: string;
}

export interface QuestionSummary {
  id: number;
  title: string;
  slug: string;
  preview: string;
  author: UserSummary;
  authorBadge?: string;
  tags: string[];
  voteCount: number;
  answerCount: number;
  viewCount: number;
  status: QuestionStatus;
  hasAcceptedAnswer: boolean;
  isBookmarked: boolean;
  userVote?: number; // +1, -1, 0
  communityName?: string;
  communitySlug?: string;
  createdAt: string;
}

export interface QuestionDetail extends QuestionSummary {
  content: string;
  acceptedAnswerId?: number;
  aiSummary?: string;
  updatedAt?: string;
}

export interface AnswerItem {
  id: number;
  questionId: number;
  content: string;
  author: UserSummary;
  authorBadge?: string;
  voteCount: number;
  isAccepted: boolean;
  userVote?: number;
  isBookmarked?: boolean;
  commentCount: number;
  createdAt: string;
  updatedAt?: string;
  comments?: CommentItem[];
}

export interface CommentItem {
  id: number;
  targetType: TargetType;
  targetId: number;
  parentCommentId?: number;
  author: UserSummary;
  content: string;
  createdAt: string;
  replies?: CommentItem[];
}

export interface NotificationItem {
  id: number;
  type: string;
  title: string;
  message: string;
  link?: string;
  isRead: boolean;
  createdAt: string;
}

export interface ReputationTransactionItem {
  id: number;
  amount: number;
  reason: string;
  createdAt: string;
}

export interface ReportItem {
  id: number;
  reporter: UserSummary;
  targetType: TargetType;
  targetId: number;
  reason: string;
  details?: string;
  status: ReportStatus;
  createdAt: string;
}

export interface AdminAnalyticsData {
  totalUsers: number;
  totalQuestions: number;
  totalAnswers: number;
  resolvedPercentage: number;
  activeUsersToday: number;
  pendingReports: number;
  questionsPerDay: { date: string; count: number }[];
  topTags: { name: string; count: number }[];
  userGrowth: { date: string; users: number }[];
}

export interface AiEnhanceRequest {
  title: string;
  content: string;
  tags?: string[];
}

export interface AiEnhanceResponse {
  improvedTitle: string;
  claritySuggestions: string[];
  recommendedTags: string[];
  missingContextNotes: string[];
  potentialDuplicates: { id: number; title: string; similarity: number }[];
}

export interface AiExplainRequest {
  questionTitle: string;
  content: string;
  targetAudience: 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED' | 'CODE_SUMMARY';
}

export interface AiExplainResponse {
  explanation: string;
  keyTakeaways: string[];
  codeBreakdown?: string;
  followUpQuestions: string[];
  learningResources: { title: string; url: string }[];
}

export interface AiChatMessage {
  id: string;
  role: 'user' | 'assistant' | 'system';
  content: string;
  timestamp: string;
  tokensUsed?: number;
}

export interface PagedResult<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data: T;
  timestamp: string;
}

export interface AuthResponse {
  token: string;
  user: UserProfile;
}
