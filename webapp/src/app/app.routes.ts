import { Routes } from '@angular/router';

import {
  adminGuard,
  alunoGuard,
  authGuard,
  coordenacaoGuard,
  guestGuard,
} from './core/auth/auth.guards';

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
    path: 'sobre',
    title: 'Sobre a plataforma · MalhaAI',
    loadComponent: () => import('./features/sobre/sobre-page').then((m) => m.SobrePage),
  },
  {
    path: 'grafo',
    title: 'Grafo curricular · MalhaAI',
    canActivate: [authGuard],
    loadComponent: () => import('./features/grafo/grafo-page').then((m) => m.GrafoPage),
  },
  {
    path: 'progresso',
    title: 'Meu progresso · MalhaAI',
    canActivate: [alunoGuard],
    loadComponent: () =>
      import('./features/progresso/progresso-page').then((m) => m.ProgressoPage),
  },
  {
    path: 'eletiva',
    title: 'Menor caminho · MalhaAI',
    canActivate: [alunoGuard],
    loadComponent: () => import('./features/eletiva/eletiva-page').then((m) => m.EletivaPage),
  },
  {
    path: 'rea',
    title: 'Elegibilidade ao REA · MalhaAI',
    canActivate: [alunoGuard],
    loadComponent: () => import('./features/rea/rea-page').then((m) => m.ReaPage),
  },
  {
    path: 'normas',
    title: 'Normas acadêmicas · MalhaAI',
    canActivate: [authGuard],
    loadComponent: () => import('./features/normas/normas-page').then((m) => m.NormasPage),
  },
  {
    path: 'coordenacao',
    title: 'Coordenação · MalhaAI',
    canActivate: [coordenacaoGuard],
    loadComponent: () =>
      import('./features/coordenacao/coordenacao-page').then((m) => m.CoordenacaoPage),
  },
  {
    path: 'admin',
    title: 'Contas e perfis · MalhaAI',
    canActivate: [adminGuard],
    loadComponent: () => import('./features/admin/admin-page').then((m) => m.AdminPage),
  },
  { path: '**', redirectTo: 'grafo' },
];
