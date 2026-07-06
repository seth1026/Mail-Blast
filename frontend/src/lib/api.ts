export const API_BASE_URL = '/api/v1';

export const getAuthToken = () => localStorage.getItem('auth_token');
export const setAuthToken = (token: string) => localStorage.setItem('auth_token', token);
export const removeAuthToken = () => localStorage.removeItem('auth_token');

export interface ApiResponse<T> {
  success: boolean;
  data?: T;
  error?: {
    code: string;
    message: string;
  };
}

export interface PageResponse<T> {
  content: T[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface RecipientList {
  id: string;
  name: string;
  totalCount: number;
  createdAt: string;
}

export interface Recipient {
  id: string;
  listId: string | null;
  email: string;
  firstName: string;
  lastName: string;
  company?: string;
  role?: string;
  jobDescription?: string;
  techStack?: string;
  createdAt: string;
}

export interface Template {
  id: string;
  name: string;
  subject: string;
  bodyHtml: string;
  useAi?: boolean;
  aiPrompt?: string;
  resumeContext?: string;
  signature?: string;
  version: number;
  active: boolean;
}

export interface Campaign {
  id: string;
  templateId: string;
  listId: string;
  oauthTokenId: string | null;
  name: string;
  status: string;
  subject: string;
  dailyLimit: number;
  scheduledAt: string | null;
  startedAt: string | null;
  completedAt: string | null;
  createdAt: string;
}

export interface CampaignRecipient {
  id: string;
  campaignId: string;
  recipient: Recipient;
  status: string;
  messageId: string | null;
  threadId: string | null;
  personalizedSubject: string | null;
  personalizedBody: string | null;
  sentAt: string | null;
  openedAt: string | null;
  openCount: number;
  replied: boolean;
  repliedAt: string | null;
  bounceReason: string | null;
  scheduledFor: string | null;
  retryCount: number;
}

export async function apiFetch<T>(endpoint: string, options: RequestInit = {}): Promise<T> {
  const token = getAuthToken();
  const headers = new Headers(options.headers || {});
  
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }
  
  if (!headers.has('Content-Type') && !(options.body instanceof FormData)) {
    headers.set('Content-Type', 'application/json');
  }

  const response = await fetch(`${API_BASE_URL}${endpoint}`, {
    ...options,
    headers,
  });

  if (response.status === 401 || response.status === 403) {
    removeAuthToken();
    window.location.href = '/login';
    throw new Error('Unauthorized');
  }

  const data: ApiResponse<T> = await response.json();

  if (!response.ok || !data.success) {
    throw new Error(data.error?.message || 'API Error');
  }

  return data.data as T;
}
