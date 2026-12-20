import { currentSection, Popup, Icon } from '../ui';
import { Dashboard } from './dashboard';
import { RouterLink } from '@angular/router';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { catchError, of } from 'rxjs';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize, forkJoin } from 'rxjs';
import { appConfig } from '../core/app-config';
import { apiErrorMessage } from '../core/api-error';
import { AuthService } from '../core/auth.service';
import { CreditApiService } from '../core/credit-api.service';
import {
  CreditNotification,
  CreditRequest,
  CreateCreditRequest,
  TelegramLink,
} from '../core/models';

@Component({
  selector: 'app-client-page',
  imports: [Dashboard, Popup, Icon, RouterLink, CurrencyPipe, DatePipe, ReactiveFormsModule],
  templateUrl: './client-page.html',
  styleUrl: './client-page.scss',
})
export class ClientPage implements OnInit {
  readonly section = currentSection();
  readonly today = new Date();
  private readonly api = inject(CreditApiService);
  readonly auth = inject(AuthService);
  readonly telegramUrl = `https://t.me/${appConfig.telegramBotUsername}`;

  readonly requests = signal<CreditRequest[]>([]);
  readonly notificationError = signal('');
  readonly notifications = signal<CreditNotification[]>([]);
  readonly telegramLink = signal<TelegramLink | null>(null);
  readonly pendingRequest = signal<CreateCreditRequest | null>(null);
  readonly lastCreated = signal<CreditRequest | null>(null);
  readonly loading = signal(false);
  readonly submitting = signal(false);
  readonly linkingTelegram = signal(false);
  readonly error = signal('');
  readonly actionError = signal('');
  readonly linkError = signal('');

  readonly requestForm = new FormGroup({
    amount: new FormControl<number | null>(null, [
      Validators.required,
      Validators.min(0.01),
      Validators.max(999999999999.99),
      Validators.pattern(/^\d+(\.\d{1,2})?$/),
    ]),
    durationMonths: new FormControl<number | null>(36, [
      Validators.required,
      Validators.min(1),
      Validators.pattern(/^\d+$/),
    ]),
  });

  ngOnInit(): void {
    this.refresh();
  }

  refresh(): void {
    this.loading.set(true);
    this.error.set('');
    forkJoin({
      requests: this.api.myCreditRequests(),
      notifications: this.api.myNotifications().pipe(
        catchError(() => {
          this.notificationError.set('Notifications indisponibles.');
          return of(null);
        }),
      ),
    })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (result) => {
          this.requests.set(result.requests);
          if (result.notifications) {
            this.notificationError.set('');
            this.notifications.set(result.notifications);
          }
        },
        error: (error: unknown) => {
          this.error.set(apiErrorMessage(error, 'Impossible de charger vos informations.'));
        },
      });
  }

  reviewRequest(): void {
    if (this.requestForm.invalid) {
      this.requestForm.markAllAsTouched();
      return;
    }
    const { amount, durationMonths } = this.requestForm.getRawValue();
    if (amount === null || durationMonths === null) {
      return;
    }
    this.actionError.set('');
    this.pendingRequest.set({ amount, durationMonths });
  }

  cancelReview(): void {
    if (!this.submitting()) this.pendingRequest.set(null);
  }

  confirmRequest(): void {
    const request = this.pendingRequest();
    if (!request || this.submitting()) {
      return;
    }
    this.submitting.set(true);
    this.actionError.set('');
    this.api
      .createCreditRequest(request, crypto.randomUUID())
      .pipe(finalize(() => this.submitting.set(false)))
      .subscribe({
        next: (created) => {
          this.lastCreated.set(created);
          this.pendingRequest.set(null);
          this.requestForm.reset({ amount: null, durationMonths: 36 });
          this.refresh();
        },
        error: (error: unknown) => {
          this.actionError.set(apiErrorMessage(error, 'La demande n’a pas pu être enregistrée.'));
        },
      });
  }

  generateTelegramLink(): void {
    this.linkingTelegram.set(true);
    this.linkError.set('');
    this.telegramLink.set(null);
    this.api
      .createTelegramLink()
      .pipe(finalize(() => this.linkingTelegram.set(false)))
      .subscribe({
        next: (link) => this.telegramLink.set(link),
        error: (error: unknown) => {
          this.linkError.set(apiErrorMessage(error, 'Impossible de générer le code de liaison.'));
        },
      });
  }

  get monthly() {
    const { amount, durationMonths } = this.requestForm.getRawValue();
    return this.requestForm.valid && amount && durationMonths ? amount / durationMonths : null;
  }
}
