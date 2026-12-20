import { AsyncPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MarkdownComponent } from 'ngx-markdown';
import { Observable } from 'rxjs';
import { BotService, BotStreamEvent } from '../services/bot.service';
import { LoadingService } from '../services/loading';

@Component({
  standalone: true,
  imports: [AsyncPipe, FormsModule, MarkdownComponent],
  selector: 'app-bot-ui',
  styleUrl: './bot-ui.css',
  templateUrl: './bot-ui.html',
})
export class BotUi {
  private readonly botService = inject(BotService);
  public readonly loadingService = inject(LoadingService);

  query = '';
  response$?: Observable<BotStreamEvent>;
  private readonly conversationId = `web-${crypto.randomUUID()}`;

  /**
   * Lance une requête en streaming vers l'assistant IA si la saisie n'est pas vide.
   */
  askAgentStream(): void {
    const trimmed = this.query.trim();
    if (!trimmed) return;
    this.response$ = this.botService.askStream(trimmed, this.conversationId);
  }
}
