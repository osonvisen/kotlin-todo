import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { InboxControllerService, InboxItem } from '../../core/api/generated';
import {RouterLink} from '@angular/router'
import { DatePipe } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatListModule } from '@angular/material/list';


@Component({
  selector: 'app-inbox',
  imports: [
    FormsModule,
    RouterLink,
    DatePipe,
    MatButtonModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatListModule,
  ],
  templateUrl: './inbox.html',
  styleUrl: './inbox.scss',
})
export class Inbox {
  private readonly inboxApi = inject(InboxControllerService);

  protected readonly items = signal<InboxItem[]>([]);
  protected readonly newTitle = signal('');

  constructor() {
    this.load();
  }

  protected capture(): void {
    const title = this.newTitle().trim();
    if (!title) {
      return;
    }
    this.inboxApi.capture({ captureRequest: { title } }).subscribe({
      next: () => {
        this.newTitle.set('');
        this.load();
      },
    });
  }

  private load(): void {
    this.inboxApi.listInbox().subscribe({ next: (items) => this.items.set(items) });
  }
}
