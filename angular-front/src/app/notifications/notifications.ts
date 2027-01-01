import { DatePipe } from '@angular/common';
import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { interval, startWith, switchMap } from 'rxjs';
import { NotificationItem } from '../model/notification.model';
import { NotificationService } from '../services/notification.service';

@Component({
  standalone: true,
  imports: [DatePipe],
  selector: 'app-notifications',
  templateUrl: './notifications.html',
})
export class Notifications implements OnInit {
  private readonly notificationService = inject(NotificationService);
  private readonly destroyRef = inject(DestroyRef);

  notifications = signal<NotificationItem[]>([]);
  errorMessage = signal<string | null>(null);
  unreadCount = computed(() => this.notifications().filter((n) => !n.read).length);

  ngOnInit(): void {
    // Rafraîchissement automatique toutes les 5 secondes
    interval(5000)
      .pipe(
        startWith(0),
        switchMap(() => this.notificationService.getMyNotifications()),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: (list) => {
          this.notifications.set(list);
          this.errorMessage.set(null);
        },
        error: (err) => {
          this.errorMessage.set(err.error?.message || 'Impossible de charger les notifications.');
        },
      });
  }

  markAsRead(item: NotificationItem): void {
    if (item.read) return;
    this.notificationService.markAsRead(item.id).subscribe({
      next: () => {
        this.notifications.update((list) =>
          list.map((n) => (n.id === item.id ? { ...n, read: true } : n))
        );
      },
    });
  }
}
