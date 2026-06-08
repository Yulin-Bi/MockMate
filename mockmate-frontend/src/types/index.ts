// App Config
export interface AppConfigRequest {
  providerName: string;
  apiKeyValue: string;
  baseUrl?: string;
  modelName?: string;
}

export interface AppConfigResponse {
  id: number;
  providerName: string;
  baseUrl?: string;
  modelName?: string;
}

// Materials
export interface MaterialResponse {
  id: number;
  type: 'RESUME' | 'JD';
  fileName: string;
  fileType: string;
  title?: string;
  summary?: string;
  createdAt: string;
}

export interface MaterialDetailResponse extends MaterialResponse {
  rawContent: string;
  parsedContent: string;
}

// Interview Config
export interface InterviewConfigRequest {
  name: string;
  questionStyle?: string;
  focusAreas?: string;
  followUpLogic?: string;
  durationMinutes?: number;
}

export interface InterviewConfigResponse {
  id: number;
  name: string;
  questionStyle?: string;
  focusAreas?: string;
  followUpLogic?: string;
  durationMinutes?: number;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

// Interview
export interface InterviewStartRequest {
  configId?: number;
  resumeMaterialId?: number;
  jdMaterialId?: number;
}

export interface InterviewAnswerRequest {
  answer: string;
}

export interface InterviewSessionResponse {
  sessionId: number;
  status: 'IN_PROGRESS' | 'COMPLETED';
  currentRound: number;
  totalQuestions: number;
  lastQuestion?: string;
  evaluation?: string;
  correctAnswer?: string;
  createdAt: string;
}

export interface InterviewMessageDto {
  id: number;
  round: number;
  role: 'AI' | 'USER';
  type: 'QUESTION' | 'ANSWER' | 'EVALUATION' | 'SYSTEM';
  content: string;
  createdAt: string;
}

// Review
export interface ReviewConversation {
  round: number;
  question: string;
  userAnswer: string;
  evaluation?: string;
  correctAnswer?: string;
}

export interface ReviewWeakness {
  id: number;
  tag: string;
  description: string;
  roundDetected: number;
  confidence: number;
  addressed: boolean;
}

export interface PromptTreeNode {
  id: number;
  question: string;
  questionType: string;
  depth: number;
  orderIndex: number;
}

export interface ReviewResponse {
  sessionId: number;
  status: string;
  totalQuestions: number;
  conversations: ReviewConversation[];
  weaknesses: ReviewWeakness[];
  promptTrees: PromptTreeNode[][];
  startedAt?: string;
  endedAt?: string;
  createdAt: string;
}

export interface PracticeRequest {
  weaknessIds: number[];
  configId?: number;
}

// Knowledge Base
export interface KnowledgeResponse {
  id: number;
  companyName: string;
  interviewStyle?: string;
  commonQuestions?: string;
  source: string;
  tags?: string;
  sourceUrl?: string;
  position?: string;
  createdAt: string;
}

export interface KnowledgeRequest {
  companyName: string;
  interviewStyle?: string;
  commonQuestions?: string;
  source?: string;
  tags?: string;
  sourceUrl?: string;
  position?: string;
}

export interface CrawlRequest {
  companyName: string;
  sourceUrl?: string;
  position?: string;
}

export interface ExtractRequest {
  content?: string;
  sourceUrl?: string;
}
