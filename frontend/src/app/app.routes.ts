import { Routes } from '@angular/router';
import { Inbox } from './pages/inbox/inbox';
import { NextActions } from './pages/next-actions/next-actions';

export const routes: Routes = [
  {path: '', redirectTo: 'inbox', pathMatch: 'full'},
  {path: 'inbox', component: Inbox},
  {path: 'next', component: NextActions},
];
