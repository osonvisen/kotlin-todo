import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Todo, TodoControllerService } from './core/api/generated';

@Component({
  imports: [FormsModule],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {
  private readonly todoApi = inject(TodoControllerService);

  protected readonly todos = signal<Todo[]>([]);
  protected readonly newTitle = signal('');

  constructor() {
    this.load();
  }


  protected add(): void {
    const title = this.newTitle().trim();
    if (!title) {
      return;
    }
    this.todoApi.create({ createTodoRequest: { title } }).subscribe({
      next: () => {
        this.newTitle.set('');
        this.load();
      },
    });
  }


  protected remove(todo: Todo): void {
    if (!confirm(`Slette "${todo.title}"?`)) return;

    this.todoApi._delete({id: todo.id! }).subscribe({next: () => this.load() })
  }

  private load(): void {
    this.todoApi.findAll().subscribe((todos) => this.todos.set(todos));
  }
}
