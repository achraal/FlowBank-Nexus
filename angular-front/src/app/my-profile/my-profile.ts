import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Account } from '../model/account.model';
import { OperationResponse, TransferRequest } from '../model/analytics.model';
import { Customer } from '../model/customer.model';
import { AccountService } from '../services/account.service';
import { CustomerService } from '../services/customer.service';
import { LoadingService } from '../services/loading';

@Component({
  standalone: true,
  imports: [CurrencyPipe, DatePipe, FormsModule],
  selector: 'app-my-profile',
  templateUrl: './my-profile.html',
})
export class MyProfile implements OnInit {
  private readonly customerService = inject(CustomerService);
  private readonly accountService = inject(AccountService);
  public readonly loadingService = inject(LoadingService);

  profile = signal<Customer | null>(null);
  myAccounts = signal<Account[]>([]);
  selectedAccountId = signal<string | null>(null);
  operations = signal<OperationResponse[]>([]);
  errorMessage = signal<string | null>(null);
  successMessage = signal<string | null>(null);

  transferForm: TransferRequest = {
    sourceAccountId: '',
    destinationAccountId: '',
    amount: 500,
    description: '',
  };

  ngOnInit(): void {
    this.customerService.getMyProfile().subscribe({
      next: (customer) => this.profile.set(customer),
      error: (err) => this.errorMessage.set(err.error?.message || 'Impossible de charger votre profil'),
    });

    this.loadMyAccounts();
  }

  loadMyAccounts(): void {
    this.accountService.getMyAccounts().subscribe({
      next: (accounts) => {
        this.myAccounts.set(accounts);
        if (accounts.length > 0 && !this.transferForm.sourceAccountId) {
          this.transferForm.sourceAccountId = accounts[0].id;
        }
      },
      error: (err) => this.errorMessage.set(err.error?.message || 'Impossible de charger vos comptes'),
    });
  }

  viewOperations(accountId: string): void {
    this.errorMessage.set(null);
    this.selectedAccountId.set(accountId);
    this.accountService.getMyAccountOperations(accountId).subscribe({
      next: (ops) => this.operations.set(ops),
      error: (err) => this.errorMessage.set(err.error?.message || 'Impossible de charger les opérations'),
    });
  }

  submitTransfer(): void {
    this.errorMessage.set(null);
    this.successMessage.set(null);
    this.accountService.transfer(this.transferForm).subscribe({
      next: () => {
        this.successMessage.set(
          `Virement de ${this.transferForm.amount} MAD effectué vers ${this.transferForm.destinationAccountId} !`
        );
        const currentSelected = this.selectedAccountId();
        this.transferForm.amount = 500;
        this.transferForm.description = '';
        this.loadMyAccounts();
        if (currentSelected) {
          this.viewOperations(currentSelected);
        }
      },
      error: (err) => this.errorMessage.set(err.error?.message || 'Erreur lors du virement'),
    });
  }
}
