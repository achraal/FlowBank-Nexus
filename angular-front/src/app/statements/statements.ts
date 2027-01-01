import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BankStatement } from '../model/statement.model';
import { AuthService } from '../services/auth.service';
import { StatementService } from '../services/statement.service';

@Component({
  standalone: true,
  imports: [DatePipe, DecimalPipe, FormsModule],
  selector: 'app-statements',
  templateUrl: './statements.html',
})
export class Statements implements OnInit {
  private readonly statementService = inject(StatementService);
  private readonly authService = inject(AuthService);

  statements = signal<BankStatement[]>([]);
  selected = signal<BankStatement | null>(null);
  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);

  isStaff = signal<boolean>(false);
  isGenerating = signal<boolean>(false);
  period = new Date().toISOString().slice(0, 7); // ex: "2026-12"

  ngOnInit(): void {
    const roles = this.authService.roles();
    const hasStaffRole =
      this.authService.hasRole('CONSEILLER') ||
      roles.includes('ADMIN') ||
      roles.includes('ROLE_ADMIN');

    this.isStaff.set(hasStaffRole);
    this.loadStatements();
  }

  loadStatements(): void {
    this.errorMessage.set(null);
    const request$ = this.isStaff()
      ? this.statementService.getAllStatements()
      : this.statementService.getMyStatements();

    request$.subscribe({
      next: (list) => this.statements.set(list),
      error: (err) =>
        this.errorMessage.set(err.error?.message || 'Impossible de charger les relevés.'),
    });
  }

  generate(): void {
    if (!this.period) return;
    this.isGenerating.set(true);
    this.errorMessage.set(null);
    this.successMessage.set(null);

    this.statementService.generateStatements(this.period).subscribe({
      next: (res) => {
        this.successMessage.set(
          `Batch terminé pour ${res.period} (statut : ${res.status}, execution #${res.jobExecutionId}).`
        );
        this.isGenerating.set(false);
        this.loadStatements();
      },
      error: (err) => {
        this.errorMessage.set(err.error?.message || 'Échec du lancement du batch.');
        this.isGenerating.set(false);
      },
    });
  }

  download(st: BankStatement): void {
    this.statementService.downloadStatement(st.id).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `releve-${st.accountId}-${st.period}.pdf`;
        a.click();
        window.URL.revokeObjectURL(url);
      },
      error: (err) =>
        this.errorMessage.set(err.error?.message || 'Impossible de télécharger le relevé.'),
    });
  }
}
