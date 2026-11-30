import { Routes } from '@angular/router';

import { guestGuard } from './core/auth/auth.guards';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  {
    path: 'login',
    title: 'Entrar · MalhaAI',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/login-page').then((m) => m.LoginPage),
  },
  {
    path: 'cadastro',
    title: 'Criar conta · MalhaAI',
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/cadastro-page').then((m) => m.CadastroPage),
  },
  { path: '**', redirectTo: 'login' },
];
