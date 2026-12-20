import { provideRouter } from '@angular/router';
import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { AuthService } from '../core/auth.service';
import { CreditApiService } from '../core/credit-api.service';
import { CreditRequest } from '../core/models';
import { ClientPage } from './client-page';

describe('ClientPage', () => {
  const createdRequest: CreditRequest = {
    reference: 'CR-TEST',
    clientSubject: 'client-subject',
    amount: 12500,
    durationMonths: 36,
    channel: 'ANGULAR',
    status: 'PENDING',
    decisionReason: null,
    decidedBy: null,
    createdAt: '2026-12-25T12:00:00Z',
    decidedAt: null,
  };
  const createCreditRequest = vi.fn(() => of(createdRequest));
  let component: ClientPage;

  beforeEach(async () => {
    createCreditRequest.mockClear();
    await TestBed.configureTestingModule({
      imports: [ClientPage],
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: { username: 'client-demo' },
        },
        {
          provide: CreditApiService,
          useValue: {
            myCreditRequests: () => of([]),
            myNotifications: () => of([]),
            createCreditRequest,
            createTelegramLink: () => of({ code: 'LINK-CODE', expiresAt: '2026-12-25T12:10:00Z' }),
          },
        },
      ],
    }).compileComponents();

    const fixture = TestBed.createComponent(ClientPage);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('does not submit until the client explicitly confirms the reviewed request', () => {
    component.requestForm.setValue({ amount: 12500, durationMonths: 36 });
    component.reviewRequest();

    expect(component.pendingRequest()).toEqual({ amount: 12500, durationMonths: 36 });
    expect(createCreditRequest).not.toHaveBeenCalled();

    component.confirmRequest();

    expect(createCreditRequest).toHaveBeenCalledOnce();
    expect(component.lastCreated()?.reference).toBe('CR-TEST');
  });

  it('updates the principal estimate only for valid values', () => {
    component.requestForm.setValue({ amount: 12000, durationMonths: 24 });
    expect(component.monthly).toBe(500);
    component.requestForm.controls.durationMonths.setValue(0);
    expect(component.monthly).toBeNull();
  });
});
