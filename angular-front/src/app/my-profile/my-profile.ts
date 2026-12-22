import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { Account } from '../model/account.model';
import { Customer } from '../model/customer.model';
import { AccountService } from '../services/account.service';
import { CustomerService } from '../services/customer.service';
import { LoadingService } from '../services/loading';

@Component({
  standalone: true,
  imports: [CurrencyPipe, DatePipe],
  selector: 'app-my-profile',
  templateUrl: './my-profile.html',
})
export class MyProfile implements OnInit {
  private readonly customerService = inject(CustomerService);
  private readonly accountService = inject(AccountService);
  public readonly loadingService = inject(LoadingService);

  profile = signal<Customer | null>(null);
  myAccounts = signal<Account[]>([]);
  errorMessage = signal<string | null>(null);

  ngOnInit(): void {
    this.customerService.getMyProfile().subscribe({
      next: (customer) => this.profile.set(customer),
      error: (err) => this.errorMessage.set(err.error?.message || 'Impossible de charger votre profil'),
    });

    this.accountService.getMyAccounts().subscribe({
      next: (accounts) => this.myAccounts.set(accounts),
      error: (err) => this.errorMessage.set(err.error?.message || 'Impossible de charger vos comptes'),
    });
  }
}
