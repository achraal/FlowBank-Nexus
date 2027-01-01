import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { MarkdownComponent } from 'ngx-markdown';
import { AuthService } from '../services/auth.service'; // adapte le chemin si besoin
import { BotService } from '../services/bot.service';
import { LoadingService } from '../services/loading';

export interface ChatMessage {
  role: 'user' | 'assistant';
  content: string;
}

@Component({
  standalone: true,
  imports: [FormsModule, MarkdownComponent],
  selector: 'app-bot-ui',
  styleUrl: './bot-ui.css',
  templateUrl: './bot-ui.html',
})
export class BotUi implements OnInit {
  private readonly botService = inject(BotService);
  private readonly authService = inject(AuthService);
  private readonly destroyRef = inject(DestroyRef);
  public readonly loadingService = inject(LoadingService);

  query = '';
  messages = signal<ChatMessage[]>([]);
  isAdvisor = signal<boolean>(false);
  private conversationId = '';

  ngOnInit(): void {
    // Détecter le rôle CONSEILLER depuis AuthService
    this.isAdvisor.set(this.authService.hasRole('CONSEILLER'));

    // Restaurer ou créer un conversationId propre à l'utilisateur connecté
    const savedId = localStorage.getItem(this.conversationKey);
    if (savedId) {
      this.conversationId = savedId;
    } else {
      this.conversationId = `web-${crypto.randomUUID()}`;
      localStorage.setItem(this.conversationKey, this.conversationId);
    }

    // Restaurer uniquement l'historique de cet utilisateur
    const savedMessages = localStorage.getItem(this.storageKey);
    if (savedMessages) {
      try {
        this.messages.set(JSON.parse(savedMessages));
      } catch {
        this.messages.set([]);
      }
    }
  }

  /**
   * Lance une requête en streaming vers l'assistant IA et ajoute l'échange à l'historique.
   */
  askAgentStream(): void {
    const trimmed = this.query.trim();
    if (!trimmed) return;

    this.query = '';

    // 1. Ajouter le message utilisateur + une bulle assistant vide à remplir en streaming
    this.messages.update((list) => [
      ...list,
      { role: 'user', content: trimmed },
      { role: 'assistant', content: '' },
    ]);
    this.saveHistory();

    // 2. Mettre à jour la dernière bulle assistant au fur et à mesure
    this.botService
      .askStream(trimmed, this.conversationId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (event) => {
          if (event.type === 'Response') {
            this.messages.update((list) => {
              const updated = [...list];
              const lastIndex = updated.length - 1;
              if (lastIndex >= 0 && updated[lastIndex].role === 'assistant') {
                updated[lastIndex] = { role: 'assistant', content: event.content ?? '' };
              }
              return updated;
            });
            this.saveHistory();
          }
        },
        error: () => {
          this.messages.update((list) => {
            const updated = [...list];
            const lastIndex = updated.length - 1;
            if (lastIndex >= 0 && updated[lastIndex].role === 'assistant') {
              updated[lastIndex] = {
                role: 'assistant',
                content: 'Une erreur est survenue lors de la communication avec l’assistant.',
              };
            }
            return updated;
          });
          this.saveHistory();
        },
      });
  }

  /**
   * Efface l'historique affiché et régénère un nouvel identifiant de conversation.
   */
  clearHistory(): void {
    this.messages.set([]);
    this.conversationId = `web-${crypto.randomUUID()}`;
    localStorage.removeItem(this.storageKey);
    localStorage.setItem(this.conversationKey, this.conversationId);
  }

  private getUserKey(): string {
    return this.authService.getUserId();
  }

  private get storageKey(): string {
    return `flowbank_chat_history_${this.getUserKey()}`;
  }

  private get conversationKey(): string {
    return `flowbank_conversation_id_${this.getUserKey()}`;
  }

  private saveHistory(): void {
    localStorage.setItem(this.storageKey, JSON.stringify(this.messages()));
  }
}
