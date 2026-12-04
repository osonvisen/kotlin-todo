import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { TodoControllerService } from './core/api/generated';
import { toSignal } from '@angular/core/rxjs-interop';

@Component({
  imports: [RouterOutlet],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {
  private readonly todoApi = inject(TodoControllerService);
  protected readonly todos = toSignal(this.todoApi.findAll(), {initialValue: [] });
}
