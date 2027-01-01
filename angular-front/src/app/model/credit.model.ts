export type CreditStatus = 'PENDING' | 'APPROVED' | 'REJECTED';
export type CreditChannel = 'ANGULAR' | 'TELEGRAM';

export interface CreditRequest {
  id: number;
  reference: string;
  amount: number;
  durationMonths: number;
  status: CreditStatus;
  decisionReason?: string;
  userSub: string;
  customerEmail?: string;
  channel: CreditChannel;
  createdAt: string;
  decidedAt?: string;
  decidedBy?: string;
}

export interface CreditCreateRequest {
  amount: number;
  durationMonths: number;
}

export interface CreditDecisionRequest {
  status: 'APPROVED' | 'REJECTED';
  decisionReason: string;
}

export interface CreditDashboard {
  totalRequests: number;
  pendingCount: number;
  approvedCount: number;
  rejectedCount: number;
  totalApprovedAmount: number;
  averageDecisionHours: number;
}

export interface TelegramLinkCode {
  linkingCode: string;
  expiresAt: string;
  alreadyLinked: boolean;
  telegramChatId?: number;
}
