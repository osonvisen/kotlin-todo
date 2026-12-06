import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  InboxControllerService,
  InboxItem,
  Todo,
  TodoControllerService,
} from './core/api/generated';

@Component({
  imports: [FormsModule],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {
  private readonly inboxApi = inject(InboxControllerService);
  private readonly todoApi = inject(TodoControllerService);

  protected readonly inbox = signal<InboxItem[]>([]);
  protected readonly todos = signal<Todo[]>([]);
  protected readonly newTitle = signal('');

  constructor() {
    this.loadInbox();
    this.loadTodos();
  }

  protected capture(): void {
    const title = this.newTitle().trim();
    if (!title) {
      return;
    }
    this.inboxApi.capture({ captureRequest: { title } }).subscribe({
      next: () => {
        this.newTitle.set('');
        this.loadInbox();
      },
    });
  }

  protected remove(todo: Todo): void {
    if (!confirm(`Slette «${todo.title}»?`)) {
      return;
    }
    this.todoApi.deleteTodo({ id: todo.id! }).subscribe({ next: () => this.loadTodos() });
  }

  private loadInbox(): void {
    this.inboxApi.listInbox().subscribe({ next: (items) => this.inbox.set(items) });
  }

  private loadTodos(): void {
    this.todoApi.listTodos().subscribe({ next: (todos) => this.todos.set(todos) });
  }
}
