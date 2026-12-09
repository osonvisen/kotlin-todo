import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Todo, TodoControllerService, TodoStatus } from '../../core/api/generated';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatListModule } from '@angular/material/list';

type StatusFilter = 'all' | TodoStatus;

interface Group {
  area: string;
  todos: { todo: Todo; action: string }[];
}

@Component({
  selector: 'app-next-actions',
  imports: [RouterLink, MatButtonToggleModule, MatListModule],
  templateUrl: './next-actions.html',
  styleUrl: './next-actions.scss',
})
export class NextActions {
  private readonly todoApi = inject(TodoControllerService);

  protected readonly TodoStatus = TodoStatus;
  protected readonly todos = signal<Todo[]>([]);
  protected readonly statusFilter = signal<StatusFilter>('all');

  protected readonly groups = computed<Group[]>(() => {
    const filter = this.statusFilter();
    const todos = this.todos()
      .filter((todo) => todo.status !== TodoStatus.Someday)
      .filter((todo) => filter === 'all' || todo.status === filter)
      .filter((todo) => todo.status !== TodoStatus.Someday && todo.status !== TodoStatus.Waiting);

    const groups = new Map<string, Group>();
    for (const todo of todos) {
      const { area, action } = splitTitle(todo.title);
      const group = groups.get(area) ?? { area, todos: [] };
      group.todos.push({ todo, action });
      groups.set(area, group);
    }

    return [...groups.values()].sort((a, b) => compareAreas(a.area, b.area));
  });

  constructor() {
    this.load();
  }

  private load(): void {
    this.todoApi.listTodos().subscribe({ next: (todos) => this.todos.set(todos) });
  }
}

const NO_PROJECT = 'Uten prosjekt';

function splitTitle(title: string): { area: string; action: string } {
  const colon = title.indexOf(':');
  if (colon <= 0) {
    return { area: NO_PROJECT, action: title };
  }
  return { area: title.slice(0, colon).trim(), action: title.slice(colon + 1).trim() };
}

function compareAreas(a: string, b: string): number {
  if (a === NO_PROJECT) return 1;
  if (b === NO_PROJECT) return -1;
  return a.localeCompare(b, 'nb');
}
