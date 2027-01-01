import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {Account, AccountRequest} from '../model/account.model';
import {OperationRequest, OperationResponse, TransferRequest} from '../model/analytics.model';

@Injectable({ providedIn: 'root' })
export class AccountService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/EBANK-SERVICE/accounts`;

  /** GET /accounts */
  getAllAccounts(): Observable<Account[]> {
    return this.http.get<Account[]>(this.baseUrl);
  }

  /** GET /accounts/{id} (avec client enrichi via OpenFeign) */
  getAccountById(id: string): Observable<Account> {
    return this.http.get<Account>(`${this.baseUrl}/${id}`);
  }

  /** GET /accounts/customer/{customerId} */
  getAccountsByCustomerId(customerId: number): Observable<Account[]> {
    return this.http.get<Account[]>(`${this.baseUrl}/customer/${customerId}`);
  }

  /** POST /accounts */
  createAccount(request: AccountRequest): Observable<Account> {
    return this.http.post<Account>(this.baseUrl, request);
  }

  /** DELETE /accounts/{id} */
  deleteAccount(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  /** PUT /accounts/{id} */
  updateAccount(id: string, request: AccountRequest): Observable<Account> {
    return this.http.put<Account>(`${this.baseUrl}/${id}`, request);
  }

  /** GET /accounts/me */
  getMyAccounts(): Observable<Account[]> {
    return this.http.get<Account[]>(`${this.baseUrl}/me`);
  }

  /** POST /accounts/{id}/operations (publie un événement Kafka) */
  recordOperation(accountId: string, request: OperationRequest): Observable<OperationResponse> {
    return this.http.post<OperationResponse>(`${this.baseUrl}/${accountId}/operations`, request);
  }

  /** GET /accounts/{id}/operations */
  getOperations(accountId: string): Observable<OperationResponse[]> {
    return this.http.get<OperationResponse[]>(`${this.baseUrl}/${accountId}/operations`);
  }
  /** GET /accounts/me/{accountId}/operations */
  getMyAccountOperations(accountId: string): Observable<OperationResponse[]> {
    return this.http.get<OperationResponse[]>(`${this.baseUrl}/me/${accountId}/operations`);
  }
  /** POST /accounts/me/transfer */
  transfer(request: TransferRequest): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/me/transfer`, request);
  }

}
