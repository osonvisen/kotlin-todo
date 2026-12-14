import { Component, computed, DestroyRef, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { InboxControllerService, InboxItem } from '../../core/api/generated';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';

type Question = 'actionable' | 'twoMinutes' |'countdown'| 'nextAction';



@Component({
  selector: 'app-process',
  imports: [
    RouterLink,
    FormsModule,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatProgressBarModule,
  ],
  templateUrl: './process.html',
  styleUrl: './process.scss',
})
export class Process {
  private readonly inboxApi = inject(InboxControllerService);
  private readonly router = inject(Router);

  /** Set when one item was tapped in the inbox; null for a full review. */
  protected readonly singleId = Number(inject(ActivatedRoute).snapshot.paramMap.get('id')) || null;

  protected readonly items = signal<InboxItem[]>([]);
  protected readonly total = signal(0);
  protected readonly loaded = signal(false);
  protected readonly question = signal<Question>('actionable');
  protected readonly nextTitle = signal('');

  protected static readonly TWO_MINUTES = 120;
  private timer?: ReturnType<typeof setInterval>;

  protected readonly secondsLeft = signal(Process.TWO_MINUTES);
  protected readonly timeUp = computed(() => this.secondsLeft() <= 0);
  protected readonly clock = computed(() => {
    const seconds = Math.max(this.secondsLeft(), 0);
    return `${Math.floor(seconds / 60)}:${String(seconds % 60).padStart(2, '0')}`;
  });

  protected readonly current = computed(() =>
    this.singleId ? this.items().find((item) => item.id === this.singleId) : this.items()[0],
  );
  protected readonly position = computed(() => this.total() - this.items().length + 1);

  constructor() {
    inject(DestroyRef).onDestroy(() => this.stopCountdown());
    this.inboxApi.listInbox().subscribe({
      next: (items) => {
        this.items.set(items);
        this.total.set(items.length);
        this.loaded.set(true);
      },
    });
  }

  protected trash(item: InboxItem): void {
    this.decide(this.inboxApi.deleteInboxItem({ id: item.id! }));
  }

  protected done(item: InboxItem): void {
    this.decide(this.inboxApi.markAsDone({ id: item.id! }));
  }

  protected askForNextAction(item: InboxItem): void {
    this.stopCountdown();
    this.nextTitle.set(item.title);
    this.question.set('nextAction');
  }

  protected startCountdown(): void {
    this.secondsLeft.set(Process.TWO_MINUTES);
    this.question.set('countdown');
    this.timer = setInterval(() => {
      this.secondsLeft.update((seconds) => seconds - 1);
      if (this.secondsLeft() <= 0) this.stopCountdown();
    }, 1000);
  }

  private stopCountdown(): void {
    clearInterval(this.timer);
    this.timer = undefined;
  }

  protected nextAction(item: InboxItem): void {
    const title = this.nextTitle().trim();
    if (!title) return;

    this.decide(this.inboxApi.makeNextAction({ id: item.id!, nextActionRequest: { title } }));
  }

  private decide(request: Observable<unknown>): void {
    this.stopCountdown();
    request.subscribe({
      next: () => {
        if (this.singleId) {
          this.router.navigate(['/inbox']);
          return;
        }
        this.question.set('actionable');
        this.inboxApi.listInbox().subscribe({ next: (items) => this.items.set(items) });
      },
    });
  }
}
