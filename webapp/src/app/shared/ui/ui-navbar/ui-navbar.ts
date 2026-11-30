import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';

import { AuthStore } from '../../../core/auth/auth.store';
import { UiButtonComponent } from '../ui-button/ui-button';

interface NavLink {
  path: string;
  label: string;
  show: boolean;
}

@Component({
  selector: 'app-ui-navbar',
  imports: [RouterLink, RouterLinkActive, UiButtonComponent],
  templateUrl: './ui-navbar.html',
  styleUrl: './ui-navbar.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UiNavbarComponent {
  private readonly auth = inject(AuthStore);
  private readonly router = inject(Router);

  readonly menuOpen = signal(false);
  readonly isAuthenticated = this.auth.isAuthenticated;
  readonly papelLabel = this.auth.papelLabel;

  readonly userLabel = computed(() => {
    const name = this.auth.displayName();
    const user = this.auth.usuario();
    return name || user?.email || '';
  });

  readonly links = computed<NavLink[]>(() => {
    const aluno = this.auth.isAluno() || this.auth.isDev();
    const coordenacao = this.auth.canGerirOferta();
    const admin = this.auth.canAdminUsuarios();

    return [
      { path: '/grafo', label: 'Grafo', show: true },
      { path: '/progresso', label: 'Progresso', show: aluno },
      { path: '/eletiva', label: 'Eletiva', show: aluno },
      { path: '/rea', label: 'REA', show: aluno },
      { path: '/normas', label: 'Normas', show: true },
      { path: '/coordenacao', label: 'Coordenação', show: coordenacao },
      { path: '/admin', label: 'Contas', show: admin },
      { path: '/sobre', label: 'Sobre', show: true },
    ].filter((link) => link.show);
  });

  toggleMenu(): void {
    this.menuOpen.update((open) => !open);
  }

  closeMenu(): void {
    this.menuOpen.set(false);
  }

  logout(): void {
    this.auth.logout();
    this.closeMenu();
    void this.router.navigateByUrl('/login');
  }
}
