import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CreditDashboard, CreditRequest, CreditStatus } from '../model/credit.model';
import { CreditService } from '../services/credit.service';

@Component({
  standalone: true,
  imports: [FormsModule, CurrencyPipe, DatePipe],
  selector: 'app-credits-admin',
  templateUrl: './credits-admin.html',
})
export class CreditsAdmin implements OnInit {
  private readonly creditService = inject(CreditService);

  dashboard = signal<CreditDashboard | null>(null);
  credits = signal<CreditRequest[]>([]);
  filterStatus = signal<CreditStatus | undefined>(undefined);
  reasons: Record<number, string> = {};
  errorMessage = signal<string | null>(null);

  ngOnInit(): void {
    this.refresh();
  }

  startDate = '';
  endDate = '';

  refresh(): void {
    const start = this.startDate || undefined;
    const end = this.endDate || undefined;

    this.creditService.getDashboard(start, end).subscribe({
      next: (d) => this.dashboard.set(d),
    });
    this.creditService.getAllCredits(this.filterStatus(), start, end).subscribe({
      next: (list) => this.credits.set(list),
      error: (err) => this.errorMessage.set(err.error?.message || 'Erreur lors du chargement des demandes'),
    });
  }

  resetFilters(): void {
    this.filterStatus.set(undefined);
    this.startDate = '';
    this.endDate = '';
    this.refresh();
  }

  decide(id: number, status: 'APPROVED' | 'REJECTED'): void {
    const reason = (this.reasons[id] || '').trim();
    if (!reason) {
      this.errorMessage.set('Le motif de décision est obligatoire.');
      return;
    }
    this.errorMessage.set(null);
    this.creditService.decide(id, { status, decisionReason: reason }).subscribe({
      next: () => {
        delete this.reasons[id];
        this.refresh();
      },
      error: (err) => this.errorMessage.set(err.error?.message || 'Erreur lors du traitement'),
    });
  }
}
