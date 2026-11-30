import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { Papel } from './auth.models';
import { AuthStore } from './auth.store';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthStore);
  const router = inject(Router);
  return auth.isAuthenticated() ? true : router.createUrlTree(['/login']);
};

export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthStore);
  const router = inject(Router);
  return auth.isAuthenticated() ? router.createUrlTree(['/grafo']) : true;
};

export function roleGuard(allowed: readonly Papel[]): CanActivateFn {
  return () => {
    const auth = inject(AuthStore);
    const router = inject(Router);
    const papel = auth.papel();
    if (!papel) {
      return router.createUrlTree(['/login']);
    }
    return allowed.includes(papel) ? true : router.createUrlTree(['/grafo']);
  };
}

export const alunoGuard = roleGuard(['ALUNO', 'DEV']);
export const coordenacaoGuard = roleGuard(['COORDENACAO', 'DEV']);
export const adminGuard = roleGuard(['DEV']);
