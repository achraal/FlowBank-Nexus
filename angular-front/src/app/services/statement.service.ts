import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { BankStatement } from '../model/statement.model';

@Injectable({ providedIn: 'root' })
export class StatementService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/EBANK-SERVICE/statements`;

  getMyStatements(): Observable<BankStatement[]> {
    return this.http.get<BankStatement[]>(`${this.baseUrl}/me`);
  }

  downloadStatement(id: number): Observable<Blob> {
    return this.http.get(`${this.baseUrl}/${id}/download`, { responseType: 'blob' });
  }

  getAllStatements(): Observable<BankStatement[]> {
    return this.http.get<BankStatement[]>(this.baseUrl);
  }

  generateStatements(period: string): Observable<{ period: string; status: string; jobExecutionId: number }> {
    return this.http.post<{ period: string; status: string; jobExecutionId: number }>(
      `${this.baseUrl}/generate?period=${encodeURIComponent(period)}`,
      {}
    );
  }

}
