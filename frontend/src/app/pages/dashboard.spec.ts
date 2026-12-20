import { TestBed } from '@angular/core/testing';
import { Dashboard } from './dashboard';
import { CreditRequest } from '../core/models';

describe('Credit dashboard', () => {
  const requests: CreditRequest[] = Array.from({ length: 8 }, (_, i) => ({
    reference: 'CR-' + i,
    clientSubject: 'customer',
    amount: 100 + i,
    durationMonths: 12,
    channel: i ? 'ANGULAR' : 'TELEGRAM',
    status: i ? 'PENDING' : 'ACCEPTED',
    decisionReason: null,
    decidedBy: null,
    decidedAt: null,
    createdAt: new Date(2026, 0, i + 1).toISOString(),
  }));
  function setup() {
    const fixture = TestBed.createComponent(Dashboard);
    fixture.componentRef.setInput('requests', requests);
    fixture.detectChanges();
    return fixture;
  }
  it('filters from the chart legend and returns to the first page', () => {
    const fixture = setup();
    const dashboard = fixture.componentInstance;
    expect(dashboard.total()).toBe(828);
    dashboard.page.set(1);
    expect(dashboard.rows().length).toBe(2);
    fixture.nativeElement.querySelector('.legend button').click();
    fixture.detectChanges();
    expect(dashboard.rows()).toEqual([requests[0]]);
    expect(dashboard.page()).toBe(0);
    expect(dashboard.count()).toBe(8);
  });
  it('combines case insensitive search with sort and pending-only mode', () => {
    const fixture = setup();
    const dashboard = fixture.componentInstance;
    dashboard.query.set(' TELEGRAM ');
    expect(dashboard.results()).toEqual([requests[0]]);
    fixture.componentRef.setInput('pendingOnly', true);
    expect(dashboard.results()).toHaveLength(0);
    dashboard.query.set('cr-');
    dashboard.sort.set('old');
    expect(dashboard.rows()[0].reference).toBe('CR-1');
    dashboard.sort.set('amount');
    expect(dashboard.rows()[0].reference).toBe('CR-7');
  });
});
