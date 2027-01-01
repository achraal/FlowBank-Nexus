import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Account } from '../model/account.model';
import { Customer, CustomerRequest } from '../model/customer.model';
import { AccountService } from '../services/account.service';
import { CustomerService } from '../services/customer.service';
import { LoadingService } from '../services/loading';

@Component({
  standalone: true,
  imports: [FormsModule, CurrencyPipe, DatePipe],
  selector: 'app-customers',
  styleUrl: './customers.css',
  templateUrl: './customers.html',
})
export class Customers implements OnInit {
  private readonly customerService = inject(CustomerService);
  private readonly accountService = inject(AccountService);
  public readonly loadingService = inject(LoadingService);

  customers = signal<Customer[]>([]);
  selectedCustomer = signal<Customer | null>(null);
  selectedCustomerAccounts = signal<Account[]>([]);
  errorMessage = signal<string | null>(null);
  editingId = signal<number | null>(null);

  form: CustomerRequest = { name: '', email: '' };

  ngOnInit(): void {
    this.loadCustomers();
  }

  loadCustomers(): void {
    this.errorMessage.set(null);
    this.customerService.getAllCustomers().subscribe({
      next: (data) => this.customers.set(data),
      error: (err) => this.errorMessage.set(err.error?.message || 'Erreur lors du chargement des clients'),
    });
  }

  viewDetails(id: number): void {
    this.errorMessage.set(null);
    this.customerService.getCustomerById(id).subscribe({
      next: (customer) => {
        this.selectedCustomer.set(customer);
        this.accountService.getAccountsByCustomerId(id).subscribe({
          next: (accounts) => this.selectedCustomerAccounts.set(accounts),
          error: () => this.selectedCustomerAccounts.set([]),
        });
      },
      error: (err) => this.errorMessage.set(err.error?.message || 'Client introuvable'),
    });
  }

  submitForm(): void {
    if (!this.form.name.trim() || !this.form.email.trim()) return;
    this.errorMessage.set(null);

    const id = this.editingId();
    const obs$ = id !== null
      ? this.customerService.updateCustomer(id, this.form)
      : this.customerService.createCustomer(this.form);

    obs$.subscribe({
      next: () => {
        this.resetForm();
        this.loadCustomers();
      },
      error: (err) => this.errorMessage.set(err.error?.message || 'Erreur lors de la sauvegarde'),
    });
  }

  startEdit(customer: Customer): void {
    this.editingId.set(customer.id);
    this.form = { name: customer.name, email: customer.email };
  }

  deleteCustomer(id: number): void {
    if (!confirm('Supprimer ce client ?')) return;
    this.customerService.deleteCustomer(id).subscribe({
      next: () => {
        if (this.selectedCustomer()?.id === id) {
          this.selectedCustomer.set(null);
          this.selectedCustomerAccounts.set([]);
        }
        this.loadCustomers();
      },
      error: (err) => this.errorMessage.set(err.error?.message || 'Erreur lors de la suppression'),
    });
  }

  resetForm(): void {
    this.editingId.set(null);
    this.form = { name: '', email: '' };
  }
}
