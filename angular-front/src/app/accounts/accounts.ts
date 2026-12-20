import { AsyncPipe, CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { catchError, map, Observable, of } from 'rxjs';
import { AccountListState, RequestStatus } from '../model/account.model';
import { AccountService } from '../services/account.service';
import { LoadingService } from '../services/loading';

@Component({
  standalone: true,
  imports: [AsyncPipe, CurrencyPipe, DatePipe],
  selector: 'app-accounts',
  styleUrl: './accounts.css',
  templateUrl: './accounts.html',
})
export class Accounts {
  private readonly accountService = inject(AccountService);
  public readonly loadingService = inject(LoadingService);
  protected readonly RequestStatus = RequestStatus;

  accounts$: Observable<AccountListState> = this.accountService.getAllAccounts().pipe(
    map((response) => ({ accounts: response, status: RequestStatus.SUCCESS })),
    catchError((err) =>
      of({
        status: RequestStatus.ERROR,
        errorMessage: err.error?.message || err.statusText || 'Erreur de chargement des comptes',
      })
    )
  );
}
