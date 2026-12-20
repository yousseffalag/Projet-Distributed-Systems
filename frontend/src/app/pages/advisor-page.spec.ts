import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { CreditApiService } from '../core/credit-api.service';
import { CreditRequest } from '../core/models';
import { AdvisorPage } from './advisor-page';

registerLocaleData(localeFr, 'fr-FR');

describe('AdvisorPage', () => {
  const pendingRequest: CreditRequest = {
    reference: 'CR-TEST',
    clientSubject: 'client-subject',
    amount: 12500,
    durationMonths: 36,
    channel: 'TELEGRAM',
    status: 'PENDING',
    decisionReason: null,
    decidedBy: null,
    createdAt: '2026-12-25T12:00:00Z',
    decidedAt: null,
  };
  const decideCreditRequest = vi.fn(() => of(pendingRequest));
  let component: AdvisorPage;

  beforeEach(async () => {
    decideCreditRequest.mockClear();
    await TestBed.configureTestingModule({
      imports: [AdvisorPage],
      providers: [
        {
          provide: CreditApiService,
          useValue: {
            advisorDashboard: () =>
              of({ pending: 1, accepted: 0, rejected: 0, averageDecisionTimeSeconds: 0 }),
            advisorCreditRequests: () => of([pendingRequest]),
            decideCreditRequest,
            creditAudit: () => of([]),
          },
        },
      ],
    }).compileComponents();

    const fixture = TestBed.createComponent(AdvisorPage);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('requires a non-blank reason before submitting a counselor decision', () => {
    component.openDecision(pendingRequest, 'REJECTED');
    component.submitDecision();

    expect(decideCreditRequest).not.toHaveBeenCalled();
    expect(component.decisionError()).toContain('obligatoire');
  });

  it('keeps confirmation visible after refreshing the dashboard', () => {
    component.openDecision(pendingRequest, 'ACCEPTED');
    component.decisionForm.controls.reason.setValue(' Dossier complet ');
    component.submitDecision();
    expect(decideCreditRequest).toHaveBeenCalledWith('CR-TEST', 'ACCEPTED', 'Dossier complet');
    expect(component.notice()).toContain('CR-TEST');
  });
});
