import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import {
  Todo,
  TodoControllerService,
  TodoStatus,
  UpdateTodoRequest,
} from '../../core/api/generated';
import { DatePipe } from '@angular/common';
import { MatButtonModule } from '@angular/material/button';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatDividerModule } from '@angular/material/divider';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';

@Component({
  selector: 'app-todo-detail',
  imports: [
    FormsModule,
    RouterLink,
    DatePipe,
    MatButtonModule,
    MatButtonToggleModule,
    MatDividerModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatProgressBarModule,
  ],
  templateUrl: './todo-detail.html',
  styleUrl: './todo-detail.scss',
})
export class TodoDetail {
  private readonly todoApi = inject(TodoControllerService);
  private readonly router = inject(Router);
  private readonly id = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));

  protected readonly TodoStatus = TodoStatus;
  protected readonly todo = signal<Todo | null>(null);
  protected readonly title = signal('');

  protected readonly waitingFor = signal('');
  protected readonly followUpOn = signal('');

  constructor() {
    this.todoApi.getTodo({ id: this.id }).subscribe({ next: (todo) => this.show(todo) });
  }

  /*
   * ---------- SAVE TITLE ----------
   * */
  protected saveTitle(): void {
    const title = this.title().trim();
    if (!title) {
      return;
    }
    this.update({ title });
  }

  /*
   * ---------- SET STATUS ----------
   * */
  protected setStatus(status: TodoStatus): void {
    this.update({ status });
  }

  protected markAsWaiting(): void {
    const followUpOn = this.followUpOn();
    if (!followUpOn) return;

    const waitingFor = this.waitingFor().trim() || undefined;
    this.todoApi
      .markAsWaiting({ id: this.id, waitingRequest: { waitingFor, followUpOn } })
      .subscribe({ next: (todo) => this.show(todo) });
  }

  /*
   * ---------- REMOVE ----------
   * */
  protected remove(): void {
    if (!confirm(`Slette «${this.todo()?.title}»?`)) {
      return;
    }
    this.todoApi.deleteTodo({ id: this.id }).subscribe({
      next: () => this.router.navigate(['/next']),
    });
  }

  /*
   * ---------- UPDATE ----------
   * */
  private update(request: UpdateTodoRequest): void {
    this.todoApi.updateTodo({ id: this.id, updateTodoRequest: request }).subscribe({
      next: (todo) => this.show(todo),
    });
  }

  private show(todo: Todo): void {
    this.todo.set(todo);
    this.title.set(todo.title);
    this.waitingFor.set(todo.waitingFor ?? '');
    this.followUpOn.set(todo.followUpOn ?? '');
  }
}
