import { api } from './api';

export interface AiCapabilities {
  activeProvider: string;
  modelName: string;
  isExternalConfigured: boolean;
  supportedFeatures: string[];
}

export interface QuestionAssistanceResult {
  suggestedTitle: string;
  readabilityScore: string;
  feedback: string;
  recommendedTags: string[];
  potentialDuplicates: {
    id: number;
    title: string;
    slug: string;
    voteCount: number;
    answerCount: number;
    similarityScore: number;
  }[];
}

export interface AnswerExplanationResult {
  mode: string;
  explanation: string;
  followUpQuestions: string[];
  learningResources: string[];
}

export const aiService = {
  async getCapabilities(): Promise<AiCapabilities> {
    return api.get<AiCapabilities>('/ai/capabilities');
  },

  async improveQuestion(data: {
    title: string;
    content: string;
    tags?: string[];
  }): Promise<QuestionAssistanceResult> {
    return api.post<QuestionAssistanceResult>('/ai/improve-question', data);
  },

  async explainAnswer(data: {
    questionTitle: string;
    answerContent: string;
    mode: 'beginner' | 'technical' | 'code' | 'summary';
  }): Promise<AnswerExplanationResult> {
    return api.post<AnswerExplanationResult>('/ai/explain-answer', data);
  },

  streamChat(
    message: string,
    onChunk: (text: string) => void,
    onDone?: () => void,
    onError?: (err: Error) => void
  ): () => void {
    const encoded = encodeURIComponent(message);
    const eventSource = new EventSource(`/api/ai/chat/stream?message=${encoded}`);

    eventSource.onmessage = (event) => {
      if (event.data === '[DONE]') {
        eventSource.close();
        if (onDone) onDone();
      } else {
        onChunk(event.data);
      }
    };

    eventSource.onerror = (err) => {
      eventSource.close();
      if (onError) onError(new Error('AI Stream connection closed'));
    };

    return () => {
      eventSource.close();
    };
  },
};
