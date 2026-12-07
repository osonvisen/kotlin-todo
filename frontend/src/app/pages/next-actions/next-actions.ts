import { Component, inject, signal, computed } from '@angular/core';
import { Todo, TodoControllerService, TodoStatus } from '../../core/api/generated';
import {RouterLink} from '@angular/router';

@Component({
  selector: 'app-next-actions',
  templateUrl: './next-actions.html',
  imports: [RouterLink],
  styleUrl: './next-actions.scss',
})
export class NextActions {
  private readonly todoApi = inject(TodoControllerService);
  protected readonly todos = signal<Todo[]>([]);
  protected readonly TodoStatus = TodoStatus;

  constructor() {
    this.load();
  }

  protected readonly nextActions = computed(() =>
    this.todos().filter((todo) => todo.status !== TodoStatus.Someday),
  );

  private load(): void {
    this.todoApi.listTodos().subscribe({ next: (todos) => this.todos.set(todos) });
  }
}
