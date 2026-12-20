export type CreditStatus = 'PENDING' | 'ACCEPTED' | 'REJECTED';
export type CreditChannel = 'ANGULAR' | 'TELEGRAM';
export type CreditDecision = 'ACCEPTED' | 'REJECTED';

export interface CreditRequest {
  reference: string;
  clientSubject: string;
  amount: number;
  durationMonths: number;
  channel: CreditChannel;
  status: CreditStatus;
  decisionReason: string | null;
  decidedBy: string | null;
  createdAt: string;
  decidedAt: string | null;
}

export interface CreateCreditRequest {
  amount: number;
  durationMonths: number;
}

export interface CreditDashboard {
  pending: number;
  accepted: number;
  rejected: number;
  averageDecisionTimeSeconds: number;
}

export interface CreditNotification {
  reference: string;
  decision: CreditDecision;
  message: string;
  createdAt: string;
}

export interface TelegramLink {
  code: string;
  expiresAt: string;
}

export interface CreditAuditEntry {
  eventId: string;
  reference: string;
  eventType: string;
  clientSubject: string;
  actorSubject: string | null;
  amount: number;
  durationMonths: number;
  channel: CreditChannel;
  status: CreditStatus;
  decisionReason: string | null;
  occurredAt: string;
}

export interface CreditRequestFilters {
  from?: string;
  to?: string;
  status?: CreditStatus;
}
