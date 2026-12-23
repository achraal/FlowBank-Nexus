import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  CreditCreateRequest,
  CreditDashboard,
  CreditDecisionRequest,
  CreditRequest,
  CreditStatus,
  TelegramLinkCode,
} from '../model/credit.model';

@Injectable({ providedIn: 'root' })
export class CreditService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/CREDIT-SERVICE`;

  createCredit(request: CreditCreateRequest): Observable<CreditRequest> {
    return this.http.post<CreditRequest>(`${this.baseUrl}/credits`, request);
  }

  getMyCredits(): Observable<CreditRequest[]> {
    return this.http.get<CreditRequest[]>(`${this.baseUrl}/credits/my`);
  }

  getAllCredits(status?: CreditStatus, startDate?: string, endDate?: string): Observable<CreditRequest[]> {
    let params = new HttpParams();
    if (status) params = params.set('status', status);
    if (startDate) params = params.set('startDate', startDate);
    if (endDate) params = params.set('endDate', endDate);
    return this.http.get<CreditRequest[]>(`${this.baseUrl}/credits`, { params });
  }

  decide(id: number, request: CreditDecisionRequest): Observable<CreditRequest> {
    return this.http.patch<CreditRequest>(`${this.baseUrl}/credits/${id}/decision`, request);
  }

  getDashboard(startDate?: string, endDate?: string): Observable<CreditDashboard> {
    let params = new HttpParams();
    if (startDate) params = params.set('startDate', startDate);
    if (endDate) params = params.set('endDate', endDate);
    return this.http.get<CreditDashboard>(`${this.baseUrl}/credits/dashboard`, { params });
  }

  generateTelegramLinkCode(): Observable<TelegramLinkCode> {
    return this.http.post<TelegramLinkCode>(`${this.baseUrl}/telegram/link-code`, {});
  }
}
