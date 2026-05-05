import api from './client';
import type {
  AppConfigRequest,
  AppConfigResponse,
  MaterialResponse,
  MaterialDetailResponse,
  InterviewConfigRequest,
  InterviewConfigResponse,
  InterviewStartRequest,
  InterviewAnswerRequest,
  InterviewSessionResponse,
  InterviewMessageDto,
  ReviewResponse,
  ReviewWeakness,
  PracticeRequest,
} from '@/types';

// ─── App Config ──────────────────────────────
export const configApi = {
  save: (data: AppConfigRequest) =>
    api.post<AppConfigResponse>('/config', data).then(r => r.data),
  get: () =>
    api.get<AppConfigResponse>('/config').then(r => r.data),
};

// ─── Materials ───────────────────────────────
export const materialsApi = {
  upload: (type: string, file: File) => {
    const form = new FormData();
    form.append('type', type);
    form.append('file', file);
    return api.post<MaterialResponse>('/materials/upload', form, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }).then(r => r.data);
  },
  list: (type?: string) =>
    api.get<MaterialResponse[]>('/materials', { params: type ? { type } : {} }).then(r => r.data),
  detail: (id: number) =>
    api.get<MaterialDetailResponse>(`/materials/${id}`).then(r => r.data),
  delete: (id: number) =>
    api.delete(`/materials/${id}`),
};

// ─── Interview Configs ───────────────────────
export const configsApi = {
  create: (data: InterviewConfigRequest) =>
    api.post<InterviewConfigResponse>('/interviews/configs', data).then(r => r.data),
  listActive: () =>
    api.get<InterviewConfigResponse[]>('/interviews/configs').then(r => r.data),
  listAll: () =>
    api.get<InterviewConfigResponse[]>('/interviews/configs/all').then(r => r.data),
  get: (id: number) =>
    api.get<InterviewConfigResponse>(`/interviews/configs/${id}`).then(r => r.data),
  update: (id: number, data: InterviewConfigRequest) =>
    api.put<InterviewConfigResponse>(`/interviews/configs/${id}`, data).then(r => r.data),
  delete: (id: number) =>
    api.delete(`/interviews/configs/${id}`),
};

// ─── Interview ───────────────────────────────
export const interviewApi = {
  start: (data: InterviewStartRequest) =>
    api.post<InterviewSessionResponse>('/interviews/start', data).then(r => r.data),
  answer: (sessionId: number, data: InterviewAnswerRequest) =>
    api.post<InterviewSessionResponse>(`/interviews/${sessionId}/answer`, data).then(r => r.data),
  end: (sessionId: number) =>
    api.post(`/interviews/${sessionId}/end`),
  listSessions: () =>
    api.get<InterviewSessionResponse[]>('/interviews').then(r => r.data),
  getHistory: (sessionId: number) =>
    api.get<InterviewMessageDto[]>(`/interviews/${sessionId}/history`).then(r => r.data),
};

// ─── Review ──────────────────────────────────
export const reviewApi = {
  get: (sessionId: number) =>
    api.get<ReviewResponse>(`/reviews/${sessionId}`).then(r => r.data),
  unresolvedWeaknesses: () =>
    api.get<ReviewWeakness[]>('/reviews/weaknesses').then(r => r.data),
  createPractice: (data: PracticeRequest) =>
    api.post<InterviewSessionResponse>('/reviews/practice', data).then(r => r.data),
};
