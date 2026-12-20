import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { appConfig } from './app-config';
import {
  CreditAuditEntry,
  CreditDashboard,
  CreditDecision,
  CreditNotification,
  CreditRequest,
  CreditRequestFilters,
  CreateCreditRequest,
  TelegramLink,
} from './models';

@Injectable({ providedIn: 'root' })
export class CreditApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = appConfig.apiBaseUrl;

  createCreditRequest(request: CreateCreditRequest, idempotencyKey: string): Observable<CreditRequest> {
    return this.http.post<CreditRequest>(`${this.baseUrl}/api/credit-requests`, request, {
      headers: { 'Idempotency-Key': idempotencyKey },
    });
  }

  myCreditRequests(): Observable<CreditRequest[]> {
    return this.http.get<CreditRequest[]>(`${this.baseUrl}/api/credit-requests/mine`);
  }

  myNotifications(): Observable<CreditNotification[]> {
    return this.http.get<CreditNotification[]>(`${this.baseUrl}/api/notifications`);
  }

  createTelegramLink(): Observable<TelegramLink> {
    return this.http.post<TelegramLink>(`${this.baseUrl}/api/telegram/link-token`, {});
  }

  advisorCreditRequests(filters: CreditRequestFilters): Observable<CreditRequest[]> {
    return this.http.get<CreditRequest[]>(`${this.baseUrl}/api/advisor/credit-requests`, {
      params: this.toParams(filters),
    });
  }

  advisorDashboard(filters: Pick<CreditRequestFilters, 'from' | 'to'>): Observable<CreditDashboard> {
    return this.http.get<CreditDashboard>(`${this.baseUrl}/api/advisor/credit-requests/dashboard`, {
      params: this.toParams(filters),
    });
  }

  decideCreditRequest(reference: string, decision: CreditDecision, reason: string): Observable<CreditRequest> {
    return this.http.put<CreditRequest>(
      `${this.baseUrl}/api/advisor/credit-requests/${encodeURIComponent(reference)}/decision`,
      { decision, reason },
    );
  }

  creditAudit(reference: string): Observable<CreditAuditEntry[]> {
    return this.http.get<CreditAuditEntry[]>(
      `${this.baseUrl}/api/advisor/audit/${encodeURIComponent(reference)}`,
    );
  }

  private toParams(filters: CreditRequestFilters): HttpParams {
    let params = new HttpParams();
    if (filters.from) {
      params = params.set('from', filters.from);
    }
    if (filters.to) {
      params = params.set('to', filters.to);
    }
    if (filters.status) {
      params = params.set('status', filters.status);
    }
    return params;
  }
}
