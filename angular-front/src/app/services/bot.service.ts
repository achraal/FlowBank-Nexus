import { HttpClient, HttpDownloadProgressEvent, HttpEventType, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface BotStreamEvent {
  type: 'Sent' | 'Response' | 'Other';
  content?: string;
}

@Injectable({ providedIn: 'root' })
export class BotService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/EBANK-BOT`;

  /**
   * Envoie une question en mode synchrone à l'agent IA.
   */
  ask(query: string, conversationId: string): Observable<string> {
    const params = new HttpParams()
      .set('query', query)
      .set('conversationId', conversationId);
    return this.http.get(`${this.baseUrl}/chat`, { params, responseType: 'text' });
  }

  /**
   * Envoie une question en mode streaming progressif à l'agent IA.
   */
  askStream(query: string, conversationId: string): Observable<BotStreamEvent> {
    const params = new HttpParams()
      .set('query', query)
      .set('conversationId', conversationId);

    return this.http
      .get(`${this.baseUrl}/chatStream`, {
        params,
        responseType: 'text',
        observe: 'events',
        reportDownloadProgress: true,
      })
      .pipe(
        map((event) => {
          switch (event.type) {
            case HttpEventType.Sent:
              return { type: 'Sent' as const };
            case HttpEventType.DownloadProgress:
              return {
                type: 'Response' as const,
                content: (event as HttpDownloadProgressEvent).partialText ?? '',
              };
            case HttpEventType.Response:
              return {
                type: 'Response' as const,
                content: event.body ?? '',
              };
            default:
              return { type: 'Other' as const };
          }
        })
      );
  }
}
