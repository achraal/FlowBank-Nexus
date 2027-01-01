import { CurrencyPipe, DatePipe } from '@angular/common';
import { AfterViewInit, Component, DestroyRef, ElementRef, inject, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Chart, registerables } from 'chart.js';
import { interval, startWith, switchMap } from 'rxjs';
import { AccountAnalytics } from '../model/analytics.model';
import { AnalyticsService } from '../services/analytics.service';

Chart.register(...registerables);

@Component({
  standalone: true,
  imports: [CurrencyPipe, DatePipe],
  selector: 'app-analytics-dashboard',
  templateUrl: './analytics-dashboard.html',
})
export class AnalyticsDashboard implements AfterViewInit {
  private readonly analyticsService = inject(AnalyticsService);
  private readonly destroyRef = inject(DestroyRef);

  private readonly tradingCanvas = viewChild<ElementRef<HTMLCanvasElement>>('tradingChart');
  private readonly balanceCanvas = viewChild<ElementRef<HTMLCanvasElement>>('balanceChart');
  private readonly cashflowCanvas = viewChild<ElementRef<HTMLCanvasElement>>('cashflowChart');

  private tradingChart?: Chart;
  private balanceChart?: Chart;
  private cashflowChart?: Chart;
  private readonly maxPoints = 20;

  stats = signal<AccountAnalytics[]>([]);
  selectedWindow = signal<AccountAnalytics | null>(null);
  lastUpdated = signal<Date | null>(null);
  errorMessage = signal<string | null>(null);

  ngAfterViewInit(): void {
    this.initBalanceChart();
    this.initCashflowChart();
    this.initTradingChart();

    interval(3000)
      .pipe(
        startWith(0),
        switchMap(() => this.analyticsService.getAllAccountAnalytics()),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: (data) => {
          this.stats.set(data);
          const now = new Date();
          this.lastUpdated.set(now);
          this.errorMessage.set(null);
          this.pushChartPoints(now);
          this.updateCashflowChart();
        },
        error: (err) => {
          this.errorMessage.set(err.error?.message || 'Service analytics temporairement indisponible.');
        },
      });
  }

  private formatShortAccountId(accountId: string, index: number): string {
    if (!accountId) return `Cpt ${index + 1}`;
    return accountId.length > 8 ? `•••• ${accountId.slice(-4)}` : accountId;
  }

  private initBalanceChart(): void {
    const canvas = this.balanceCanvas()?.nativeElement;
    if (!canvas) return;

    this.balanceChart = new Chart(canvas, {
      type: 'line',
      data: {
        labels: ['Lun.', 'Mar.', 'Mer.', 'Jeu.', 'Ven.', 'Sam.', 'Dim.'],
        datasets: [
          {
            label: 'Solde (MAD)',
            data: [],
            borderColor: '#1D3FBF',
            backgroundColor: 'transparent',
            borderWidth: 2,
            pointRadius: 3,
            pointBackgroundColor: '#1D3FBF',
            tension: 0.25,
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        animation: false,
        plugins: { legend: { display: false } },
        scales: {
          x: {
            grid: { display: false },
            ticks: { color: '#475467', font: { family: 'Inter', size: 12 } },
          },
          y: {
            grid: { color: '#E4E7EC' },
            ticks: {
              color: '#475467',
              font: { family: 'Inter', size: 12 },
              callback: (val) => `${(Number(val) / 1000).toFixed(0)} k`,
            },
          },
        },
      },
    });
  }

  private initCashflowChart(): void {
    const canvas = this.cashflowCanvas()?.nativeElement;
    if (!canvas) return;

    this.cashflowChart = new Chart(canvas, {
      type: 'bar',
      data: {
        labels: [],
        datasets: [
          {
            label: 'Crédits',
            data: [],
            backgroundColor: '#067647',
            borderRadius: 4,
          },
          {
            label: 'Débits',
            data: [],
            backgroundColor: '#B42318',
            borderRadius: 4,
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        animation: false,
        plugins: {
          legend: { display: false },
          tooltip: {
            callbacks: {
              title: (items) => {
                const idx = items[0]?.dataIndex ?? 0;
                const acc = this.stats()[idx];
                return acc ? `Compte : ${acc.accountId}` : '';
              },
            },
          },
        },
        scales: {
          x: {
            grid: { display: false },
            ticks: {
              color: '#475467',
              font: { family: 'IBM Plex Mono', size: 11 },
              maxRotation: 0,
              autoSkip: false,
            },
          },
          y: {
            beginAtZero: true,
            grid: { color: '#E4E7EC' },
            ticks: {
              color: '#475467',
              font: { family: 'Inter', size: 12 },
              callback: (val) => `${(Number(val) / 1000).toFixed(0)} k`,
            },
          },
        },
      },
    });
  }

  private initTradingChart(): void {
    const canvas = this.tradingCanvas()?.nativeElement;
    if (!canvas) return;

    this.tradingChart = new Chart(canvas, {
      type: 'line',
      data: {
        labels: [],
        datasets: [
          {
            label: 'Crédits (MAD)',
            data: [],
            borderColor: '#067647',
            backgroundColor: 'rgba(6, 118, 71, 0.12)',
            fill: true,
            tension: 0.35,
            pointRadius: 3,
          },
          {
            label: 'Débits (MAD)',
            data: [],
            borderColor: '#B42318',
            backgroundColor: 'rgba(180, 35, 24, 0.10)',
            fill: true,
            tension: 0.35,
            pointRadius: 3,
          },
          {
            label: 'Flux Net (MAD)',
            data: [],
            borderColor: '#1D3FBF',
            backgroundColor: 'transparent',
            borderWidth: 2,
            borderDash: [5, 5],
            fill: false,
            tension: 0.35,
            pointRadius: 3,
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        animation: false,
        interaction: { mode: 'index', intersect: false },
        plugins: { legend: { position: 'top' } },
        scales: {
          x: { grid: { color: 'rgba(0,0,0,0.05)' } },
          y: { beginAtZero: true, grid: { color: 'rgba(0,0,0,0.08)' } },
        },
      },
    });
  }

  private pushChartPoints(timestamp: Date): void {
    const label = timestamp.toLocaleTimeString('fr-FR', { hour12: false });
    const credit = this.getTotalCredit();
    const debit = this.getTotalDebit();
    const net = credit - debit;

    if (this.tradingChart) {
      const labels = this.tradingChart.data.labels as string[];
      labels.push(label);
      (this.tradingChart.data.datasets[0].data as number[]).push(credit);
      (this.tradingChart.data.datasets[1].data as number[]).push(debit);
      (this.tradingChart.data.datasets[2].data as number[]).push(net);

      if (labels.length > this.maxPoints) {
        labels.shift();
        this.tradingChart.data.datasets.forEach((ds) => (ds.data as number[]).shift());
      }
      this.tradingChart.update('none');
    }

    if (this.balanceChart) {
      const now = new Date();
      const labels: string[] = [];
      for (let i = 6; i >= 0; i--) {
        const d = new Date(now);
        d.setDate(now.getDate() - i);
        labels.push(d.toLocaleDateString('fr-FR', { weekday: 'short' }));
      }
      const weeklySeries = Array(6).fill(0).concat(net);
      this.balanceChart.data.labels = labels;
      this.balanceChart.data.datasets[0].data = weeklySeries;
      this.balanceChart.update('none');
    }
  }

  private updateCashflowChart(): void {
    if (!this.cashflowChart) return;
    const rows = this.stats();
    this.cashflowChart.data.labels = rows.map((s, i) => this.formatShortAccountId(s.accountId, i));
    this.cashflowChart.data.datasets[0].data = rows.map((s) => s.totalCredit);
    this.cashflowChart.data.datasets[1].data = rows.map((s) => s.totalDebit);
    this.cashflowChart.update('none');
  }

  viewWindow(accountId: string): void {
    this.analyticsService.getAccountWindowAnalytics(accountId).subscribe({
      next: (data) => this.selectedWindow.set(data),
      error: (err) => this.errorMessage.set(err.error?.message || 'Erreur lors du chargement de la fenêtre.'),
    });
  }

  getTotalOperations(): number {
    return this.stats().reduce((sum, s) => sum + s.operationCount, 0);
  }

  getTotalDebit(): number {
    return this.stats().reduce((sum, s) => sum + s.totalDebit, 0);
  }

  getTotalCredit(): number {
    return this.stats().reduce((sum, s) => sum + s.totalCredit, 0);
  }

  getNetFlow(): number {
    return this.getTotalCredit() - this.getTotalDebit();
  }
}
