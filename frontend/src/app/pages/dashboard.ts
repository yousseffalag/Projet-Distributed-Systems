import { Component, computed, input, output, signal, linkedSignal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { CreditDashboard, CreditRequest, CreditStatus } from '../core/models';
import { Icon, Popup } from '../ui';

@Component({
  selector: 'credit-dashboard',
  imports: [Icon, Popup, CurrencyPipe, DatePipe],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class Dashboard {
  requests = input.required<CreditRequest[]>();
  overview = input(true);
  advisor = input(false);
  pendingOnly = input(false);
  loading = input(false);
  stats = input<CreditDashboard | null>(null);
  delay = input('');
  audit = output<CreditRequest>();
  accept = output<CreditRequest>();
  reject = output<CreditRequest>();
  detail = signal<CreditRequest | null>(null);
  hidden = signal(false);
  query = signal('');
  filter = signal<CreditStatus | ''>('');
  sort = signal('recent');
  labels = { ACCEPTED: 'Acceptée', PENDING: 'En attente', REJECTED: 'Refusée' };
  total = computed(
    () => this.requests().reduce((sum, r) => sum + Math.round(r.amount * 100), 0) / 100,
  );
  counts = computed(() => {
    const data = this.stats();
    if (data) return data;
    const counts = { accepted: 0, pending: 0, rejected: 0 };
    for (const r of this.requests())
      counts[
        r.status === 'PENDING' ? 'pending' : r.status === 'ACCEPTED' ? 'accepted' : 'rejected'
      ]++;
    return counts;
  });
  sections = computed(
    () =>
      [
        { key: 'ACCEPTED', label: 'Acceptées', value: this.counts().accepted, color: '#6548ef' },
        { key: 'PENDING', label: 'En attente', value: this.counts().pending, color: '#ffb443' },
        { key: 'REJECTED', label: 'Refusées', value: this.counts().rejected, color: '#fa7987' },
      ] as const,
  );
  count = computed(() => this.sections().reduce((n, item) => n + item.value, 0));
  chart = computed(() => {
    if (!this.count()) return '#eeeef7';
    let start = 0;
    return (
      'conic-gradient(' +
      this.sections()
        .filter((s) => s.value)
        .map((s) => {
          const end = start + (s.value / this.count()) * 100;
          const segment = s.color + ' ' + start + '% ' + end + '%';
          start = end;
          return segment;
        })
        .join(',') +
      ')'
    );
  });
  results = computed(() => {
    const term = this.query().trim().toLowerCase();
    const status = this.pendingOnly() ? 'PENDING' : this.filter();
    const sort = this.sort();
    return this.requests()
      .filter(
        (r) =>
          (!status || r.status === status) &&
          [
            r.reference,
            this.advisor() ? r.clientSubject : '',
            String(r.amount),
            r.channel === 'ANGULAR' ? 'E-Bank' : 'Telegram',
          ].some((v) => v.toLowerCase().includes(term)),
      )
      .sort((a, b) =>
        sort === 'amount'
          ? b.amount - a.amount
          : (Date.parse(b.createdAt) - Date.parse(a.createdAt)) * (sort === 'old' ? -1 : 1),
      );
  });
  page = linkedSignal(() => {
    this.results();
    return 0;
  });
  rows = computed(() => this.results().slice(this.page() * 6, this.page() * 6 + 6));
  reset() {
    this.filter.set('');
    this.query.set('');
    this.sort.set('recent');
  }
}
