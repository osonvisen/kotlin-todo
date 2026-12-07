import { Component, inject, signal } from '@angular/core';
import { Todo, TodoControllerService, TodoStatus } from '../../core/api/generated';

@Component({
  selector: 'app-next-actions',
  templateUrl: './next-actions.html',
  styleUrl: './next-actions.scss',
})
export class NextActions {
  private readonly todoApi = inject(TodoControllerService);
  protected readonly todos = signal<Todo[]>([]);
  protected readonly TodoStatus = TodoStatus;

  constructor() {
    this.load();
  }

  protected remove(todo: Todo): void {
    if (!confirm(`Slette «${todo.title}»?`)) {
      return;
    }
    this.todoApi.deleteTodo({ id: todo.id! }).subscribe({ next: () => this.load() });
  }

  protected toggleDone(todo: Todo): void {
    const status = todo.status === TodoStatus.Done ? TodoStatus.NotStarted : TodoStatus.Done;
    this.todoApi.updateTodo({id: todo.id!, updateTodoRequest: { status } }).subscribe({next: () => this.load(),
      });
  }

  private load(): void {
    this.todoApi.listTodos().subscribe({ next: (todos) => this.todos.set(todos) });
  }
}
