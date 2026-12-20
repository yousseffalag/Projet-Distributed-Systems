import { currentSection, Popup, Icon } from '../ui';
import { Dashboard } from './dashboard';

import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize, forkJoin } from 'rxjs';
import { apiErrorMessage } from '../core/api-error';
import { CreditApiService } from '../core/credit-api.service';
import {
  CreditAuditEntry,
  CreditDashboard,
  CreditDecision,
  CreditRequest,
  CreditStatus,
} from '../core/models';

@Component({
  selector: 'app-advisor-page',
  imports: [Dashboard, Popup, Icon, CurrencyPipe, DatePipe, ReactiveFormsModule],
  templateUrl: './advisor-page.html',
  styleUrl: './advisor-page.scss',
})
export class AdvisorPage implements OnInit {
  readonly section = currentSection();
  readonly today = new Date();
  private readonly api = inject(CreditApiService);

  readonly dashboard = signal<CreditDashboard | null>(null);
  readonly requests = signal<CreditRequest[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly notice = signal('');
  readonly selectedRequest = signal<CreditRequest | null>(null);
  readonly submittingDecision = signal(false);
  readonly decisionError = signal('');
  readonly auditReference = signal<string | null>(null);
  readonly auditEntries = signal<CreditAuditEntry[]>([]);
  readonly auditLoading = signal(false);
  readonly auditError = signal('');

  readonly filters = new FormGroup({
    from: new FormControl('', { nonNullable: true }),
    to: new FormControl('', { nonNullable: true }),
  });

  readonly decisionForm = new FormGroup({
    decision: new FormControl<CreditDecision | null>(null, Validators.required),
    reason: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.maxLength(1000)],
    }),
  });

  ngOnInit(): void {
    this.refresh();
  }

  refresh(): void {
    const values = this.filters.getRawValue();
    if (values.from && values.to && values.from > values.to) {
      this.error.set('La date de début doit être antérieure ou égale à la date de fin.');
      return;
    }

    this.loading.set(true);
    this.error.set('');

    const from = values.from ? this.toStartOfDay(values.from) : undefined;
    const to = values.to ? this.toEndOfDay(values.to) : undefined;

    forkJoin({
      dashboard: this.api.advisorDashboard({ from, to }),
      requests: this.api.advisorCreditRequests({ from, to }),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (result) => {
          this.dashboard.set(result.dashboard);
          this.requests.set(result.requests);
        },
        error: (error: unknown) => {
          this.error.set(apiErrorMessage(error, 'Impossible de charger le tableau de bord.'));
        },
      });
  }

  clearFilters(): void {
    this.filters.reset({ from: '', to: '' });
    this.refresh();
  }

  openDecision(request: CreditRequest, decision: CreditDecision): void {
    if (request.status !== 'PENDING') {
      return;
    }
    this.notice.set('');
    this.selectedRequest.set(request);
    this.decisionError.set('');
    this.decisionForm.reset({ decision, reason: '' });
  }

  closeDecision(): void {
    if (!this.submittingDecision()) {
      this.selectedRequest.set(null);
    }
  }

  submitDecision(): void {
    const request = this.selectedRequest();
    const { decision, reason } = this.decisionForm.getRawValue();
    if (!request || !decision || this.submittingDecision()) {
      this.decisionForm.markAllAsTouched();
      return;
    }
    const trimmedReason = reason.trim();
    if (!trimmedReason || this.decisionForm.invalid) {
      this.decisionForm.controls.reason.markAsTouched();
      this.decisionError.set('Le motif de décision est obligatoire.');
      return;
    }

    this.submittingDecision.set(true);
    this.decisionError.set('');
    this.api
      .decideCreditRequest(request.reference, decision, trimmedReason)
      .pipe(finalize(() => this.submittingDecision.set(false)))
      .subscribe({
        next: () => {
          this.selectedRequest.set(null);
          this.notice.set(`La demande ${request.reference} a été traitée.`);
          this.refresh();
        },
        error: (error: unknown) => {
          this.decisionError.set(
            apiErrorMessage(error, 'La décision n’a pas pu être enregistrée.'),
          );
        },
      });
  }

  private auditSubscription?: import('rxjs').Subscription;
  showAudit(request: CreditRequest): void {
    this.auditSubscription?.unsubscribe();
    this.auditReference.set(request.reference);
    this.auditEntries.set([]);
    this.auditError.set('');
    this.auditLoading.set(true);
    this.auditSubscription = this.api
      .creditAudit(request.reference)
      .pipe(finalize(() => this.auditLoading.set(false)))
      .subscribe({
        next: (entries) => this.auditEntries.set(entries),
        error: (error: unknown) => {
          this.auditError.set(
            apiErrorMessage(error, 'Impossible de charger l’historique d’audit.'),
          );
        },
      });
  }

  closeAudit(): void {
    this.auditReference.set(null);
  }

  statusLabel(status: CreditStatus): string {
    return {
      PENDING: 'En attente',
      ACCEPTED: 'Acceptée',
      REJECTED: 'Refusée',
    }[status];
  }

  formatDuration(seconds: number): string {
    if (!Number.isFinite(seconds) || seconds < 0) {
      return '—';
    }
    if (seconds < 60) {
      return `${Math.round(seconds)} s`;
    }
    const minutes = Math.round(seconds / 60);
    const hours = Math.floor(minutes / 60);
    const remainingMinutes = minutes % 60;
    return hours ? `${hours} h ${remainingMinutes} min` : `${minutes} min`;
  }

  private toStartOfDay(date: string): string {
    return new Date(`${date}T00:00:00`).toISOString();
  }

  private toEndOfDay(date: string): string {
    return new Date(`${date}T23:59:59.999`).toISOString();
  }
}
