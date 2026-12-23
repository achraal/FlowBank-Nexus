import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Account, AccountRequest } from '../model/account.model';
import { Customer } from '../model/customer.model';
import { AccountService } from '../services/account.service';
import { CustomerService } from '../services/customer.service';
import { LoadingService } from '../services/loading';
import {OperationRequest, OperationResponse} from '../model/analytics.model';

@Component({
  standalone: true,
  imports: [CurrencyPipe, DatePipe, FormsModule],
  selector: 'app-accounts',
  styleUrl: './accounts.css',
  templateUrl: './accounts.html',
})
export class Accounts implements OnInit {
  private readonly accountService = inject(AccountService);
  private readonly customerService = inject(CustomerService);
  public readonly loadingService = inject(LoadingService);

  accounts = signal<Account[]>([]);
  customers = signal<Customer[]>([]);
  selectedAccount = signal<Account | null>(null);
  editingId = signal<string | null>(null);
  errorMessage = signal<string | null>(null);
  operations = signal<OperationResponse[]>([]);

  filterCustomerId: number | null = null;
  form: AccountRequest = { balance: 0, type: 'CURRENT', customerId: 0 };
  opForm: OperationRequest = { type: 'CREDIT', amount: 1000, description: '' };

  ngOnInit(): void {
    this.loadCustomers();
    this.loadAllAccounts();
  }

  loadCustomers(): void {
    this.customerService.getAllCustomers().subscribe({
      next: (data) => {
        this.customers.set(data);
        if (data.length > 0 && !this.form.customerId) {
          this.form.customerId = data[0].id;
        }
      },
      error: () => this.errorMessage.set('Impossible de charger la liste des clients'),
    });
  }

  loadAllAccounts(): void {
    this.errorMessage.set(null);
    this.filterCustomerId = null;
    this.accountService.getAllAccounts().subscribe({
      next: (data) => this.accounts.set(data),
      error: (err) => this.errorMessage.set(err.error?.message || 'Erreur lors du chargement des comptes'),
    });
  }

  filterByCustomer(): void {
    if (!this.filterCustomerId) {
      this.loadAllAccounts();
      return;
    }
    this.errorMessage.set(null);
    this.accountService.getAccountsByCustomerId(this.filterCustomerId).subscribe({
      next: (data) => this.accounts.set(data),
      error: (err) => this.errorMessage.set(err.error?.message || 'Erreur lors du filtrage'),
    });
  }

  loadOperations(accountId: string): void {
    this.accountService.getOperations(accountId).subscribe({
      next: (ops) => this.operations.set(ops),
      error: () => this.operations.set([]),
    });
  }

  viewDetails(id: string): void {
    this.errorMessage.set(null);
    this.loadOperations(id);
    this.accountService.getAccountById(id).subscribe({
      next: (acc) => this.selectedAccount.set(acc),
      error: (err) => this.errorMessage.set(err.error?.message || 'Compte introuvable'),
    });

  }

  submitOperation(): void {
    const acc = this.selectedAccount();
    if (!acc) return;
    this.errorMessage.set(null);
    this.accountService.recordOperation(acc.id, this.opForm).subscribe({
      next: () => {
        this.opForm = { type: 'CREDIT', amount: 1000, description: '' };
        this.viewDetails(acc.id);
        this.loadAllAccounts();
      },
      error: (err) => this.errorMessage.set(err.error?.message || 'Erreur lors de l\'opération'),
    });
  }

  submitForm(): void {
    if (!this.form.customerId) {
      this.errorMessage.set('Veuillez sélectionner un client.');
      return;
    }
    this.errorMessage.set(null);

    const id = this.editingId();
    const obs$ = id !== null
      ? this.accountService.updateAccount(id, this.form)
      : this.accountService.createAccount(this.form);

    obs$.subscribe({
      next: () => {
        this.resetForm();
        this.loadAllAccounts();
      },
      error: (err) => this.errorMessage.set(err.error?.message || 'Erreur lors de la sauvegarde du compte'),
    });
  }

  startEdit(account: Account): void {
    this.editingId.set(account.id);
    this.form = {
      balance: account.balance,
      type: account.type,
      customerId: account.customerId,
    };
  }

  resetForm(): void {
    this.editingId.set(null);
    this.form = {
      balance: 0,
      type: 'CURRENT',
      customerId: this.customers().length > 0 ? this.customers()[0].id : 0,
    };
  }

  deleteAccount(id: string): void {
    if (!confirm('Supprimer ce compte bancaire ?')) return;
    this.accountService.deleteAccount(id).subscribe({
      next: () => {
        if (this.selectedAccount()?.id === id) {
          this.selectedAccount.set(null);
        }
        this.loadAllAccounts();
      },
      error: (err) => this.errorMessage.set(err.error?.message || 'Erreur lors de la suppression'),
    });
  }
}
