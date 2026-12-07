import { Component, inject, signal } from '@angular/core';
import { Todo, TodoControllerService } from '../../core/api/generated';

@Component({
  selector: 'app-next-actions',
  templateUrl: './next-actions.html',
  styleUrl: './next-actions.scss',
})
export class NextActions {
  private readonly todoApi = inject(TodoControllerService);

  protected readonly todos = signal<Todo[]>([]);

  constructor() {
    this.load();
  }

  protected remove(todo: Todo): void {
    if (!confirm(`Slette «${todo.title}»?`)) {
      return;
    }
    this.todoApi.deleteTodo({ id: todo.id! }).subscribe({ next: () => this.load() });
  }

  private load(): void {
    this.todoApi.listTodos().subscribe({ next: (todos) => this.todos.set(todos) });
  }
}
