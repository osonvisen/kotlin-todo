import { Routes } from '@angular/router';
import { Inbox } from './pages/inbox/inbox';
import { NextActions } from './pages/next-actions/next-actions';
import { Process } from './pages/process/process';
import { TodoDetail } from './pages/todo-detail/todo-detail';
import { Waiting } from './pages/waiting/waiting';

export const routes: Routes = [
  { path: '', redirectTo: 'inbox', pathMatch: 'full' },
  { path: 'inbox', component: Inbox },
  { path: 'inbox/process', component: Process },
  { path: 'inbox/process/:id', component: Process },
  { path: 'next', component: NextActions },
  { path: 'next/:id', component: TodoDetail },
  { path: 'waiting', component: Waiting },
];
