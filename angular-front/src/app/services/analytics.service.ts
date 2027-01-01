import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {AccountAnalytics, TransferRequest} from '../model/analytics.model';

@Injectable({ providedIn: 'root' })
export class AnalyticsService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/ANALYTICS-SERVICE/analytics`;

  /**
   * Récupère les statistiques cumulées par compte calculées par Kafka Streams.
   */
  getAllAccountAnalytics(): Observable<AccountAnalytics[]> {
    return this.http.get<AccountAnalytics[]>(`${this.baseUrl}/accounts`);
  }

  /**
   * Récupère les statistiques sur la fenêtre glissante récente pour un compte.
   */
  getAccountWindowAnalytics(accountId: string): Observable<AccountAnalytics> {
    return this.http.get<AccountAnalytics>(`${this.baseUrl}/accounts/${accountId}/window`);
  }
  
  /** POST /accounts/me/transfer */
  transfer(request: TransferRequest): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/me/transfer`, request);
  }

}
