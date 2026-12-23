import { CurrencyPipe, DatePipe } from '@angular/common';
import { AfterViewInit, Component, DestroyRef, ElementRef, inject, OnInit, signal, viewChild } from '@angular/core';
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
export class AnalyticsDashboard implements OnInit, AfterViewInit {
  private readonly analyticsService = inject(AnalyticsService);
  private readonly destroyRef = inject(DestroyRef);

  private readonly chartCanvas = viewChild<ElementRef<HTMLCanvasElement>>('tradingChart');
  private chart?: Chart;
  private readonly maxPoints = 20;

  stats = signal<AccountAnalytics[]>([]);
  selectedWindow = signal<AccountAnalytics | null>(null);
  lastUpdated = signal<Date | null>(null);
  errorMessage = signal<string | null>(null);

  ngAfterViewInit(): void {
    this.initChart();
  }

  ngOnInit(): void {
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
          this.pushChartPoint(now);
        },
        error: (err) => {
          this.errorMessage.set(err.error?.message || 'Service analytics temporairement indisponible.');
        },
      });
  }

  private initChart(): void {
    const canvas = this.chartCanvas()?.nativeElement;
    if (!canvas) return;

    this.chart = new Chart(canvas, {
      type: 'line',
      data: {
        labels: [],
        datasets: [
          {
            label: 'Crédits (MAD)',
            data: [],
            borderColor: '#198754',
            backgroundColor: 'rgba(25, 135, 84, 0.15)',
            fill: true,
            tension: 0.35,
            pointRadius: 3,
          },
          {
            label: 'Débits (MAD)',
            data: [],
            borderColor: '#dc3545',
            backgroundColor: 'rgba(220, 53, 69, 0.12)',
            fill: true,
            tension: 0.35,
            pointRadius: 3,
          },
          {
            label: 'Flux Net (MAD)',
            data: [],
            borderColor: '#0d6efd',
            backgroundColor: 'rgba(13, 110, 253, 0.08)',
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
        animation: { duration: 400 },
        interaction: { mode: 'index', intersect: false },
        plugins: {
          legend: { position: 'top' },
        },
        scales: {
          x: { grid: { color: 'rgba(0,0,0,0.05)' } },
          y: { beginAtZero: true, grid: { color: 'rgba(0,0,0,0.08)' } },
        },
      },
    });
  }

  private pushChartPoint(timestamp: Date): void {
    if (!this.chart) return;
    const label = timestamp.toLocaleTimeString('fr-FR', { hour12: false });
    const credit = this.getTotalCredit();
    const debit = this.getTotalDebit();
    const net = credit - debit;

    const labels = this.chart.data.labels as string[];
    labels.push(label);
    (this.chart.data.datasets[0].data as number[]).push(credit);
    (this.chart.data.datasets[1].data as number[]).push(debit);
    (this.chart.data.datasets[2].data as number[]).push(net);

    if (labels.length > this.maxPoints) {
      labels.shift();
      this.chart.data.datasets.forEach((ds) => (ds.data as number[]).shift());
    }

    this.chart.update();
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
}
