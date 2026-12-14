import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Todo, TodoControllerService, TodoStatus } from '../../core/api/generated';
import { DatePipe } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';

@Component({
  selector: 'app-waiting',
  imports: [RouterLink, DatePipe, MatIconModule, MatListModule],
  templateUrl: './waiting.html',
  styleUrl: './waiting.scss',
})
export class Waiting {
  private readonly todoApi = inject(TodoControllerService);

  /** Today as YYYY-MM-DD in the user's own time zone. */
  protected readonly today = new Date().toLocaleDateString('sv-SE');

  protected readonly todos = signal<Todo[]>([]);
  protected readonly waiting = computed(() =>
    this.todos()
      .filter((todo) => todo.status === TodoStatus.Waiting)
      .sort((a, b) => (a.followUpOn ?? '').localeCompare(b.followUpOn ?? '')),
  );

  constructor() {
    this.todoApi.listTodos().subscribe({ next: (todos) => this.todos.set(todos) });
  }
}
