import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { interval, startWith, switchMap } from 'rxjs';
import { CreditCreateRequest, CreditRequest, TelegramLinkCode } from '../model/credit.model';
import { CreditService } from '../services/credit.service';

@Component({
  standalone: true,
  imports: [FormsModule, CurrencyPipe, DatePipe],
  selector: 'app-my-credits',
  templateUrl: './my-credits.html',
})
export class MyCredits implements OnInit {
  private readonly creditService = inject(CreditService);
  private readonly destroyRef = inject(DestroyRef);

  myCredits = signal<CreditRequest[]>([]);
  lastReference = signal<string | null>(null);
  telegramLink = signal<TelegramLinkCode | null>(null);
  copied = signal(false);
  errorMessage = signal<string | null>(null);

  form: CreditCreateRequest = { amount: 50000, durationMonths: 24 };

  ngOnInit(): void {
    // Rafraîchissement automatique toutes les 5 secondes
    interval(5000)
      .pipe(
        startWith(0),
        switchMap(() => this.creditService.getMyCredits()),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: (data) => {
          this.myCredits.set(data);
          this.errorMessage.set(null);
        },
        error: (err) => {
          this.errorMessage.set(err.error?.message || 'Erreur lors du chargement de vos demandes');
        },
      });
  }

  loadMyCredits(): void {
    this.creditService.getMyCredits().subscribe({
      next: (data) => this.myCredits.set(data),
      error: (err) => this.errorMessage.set(err.error?.message || 'Erreur lors du chargement de vos demandes'),
    });
  }

  submitCredit(): void {
    if (!confirm(`Confirmez-vous la demande de ${this.form.amount} MAD sur ${this.form.durationMonths} mois ?`)) {
      return;
    }
    this.errorMessage.set(null);
    this.lastReference.set(null);
    this.creditService.createCredit(this.form).subscribe({
      next: (created) => {
        this.lastReference.set(created.reference);
        this.loadMyCredits();
      },
      error: (err) => this.errorMessage.set(err.error?.message || 'Erreur lors du dépôt de la demande'),
    });
  }

  generateTelegramCode(): void {
    this.errorMessage.set(null);
    this.copied.set(false);
    this.creditService.generateTelegramLinkCode().subscribe({
      next: (res) => this.telegramLink.set(res),
      error: (err) => this.errorMessage.set(err.error?.message || 'Erreur lors de la génération du code'),
    });
  }

  copyCommand(code: string): void {
    navigator.clipboard.writeText(`/link ${code}`);
    this.copied.set(true);
    setTimeout(() => this.copied.set(false), 2000);
  }
}
