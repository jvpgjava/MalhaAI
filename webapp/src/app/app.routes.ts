import { Routes } from '@angular/router';

import { authGuard, guestGuard } from './core/auth/auth.guards';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'grafo' },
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
  {
    path: 'grafo',
    title: 'Grafo curricular · MalhaAI',
    canActivate: [authGuard],
    loadComponent: () => import('./features/grafo/grafo-page').then((m) => m.GrafoPage),
  },
  { path: '**', redirectTo: 'grafo' },
];
