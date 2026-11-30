import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { AuthStore } from '../../core/auth/auth.store';
import { safeErrorMessage } from '../../core/http/safe-error';
import { UiButtonComponent } from '../../shared/ui/ui-button/ui-button';
import { UiInputComponent, isEmailValido, mascararEmail } from '../../shared/ui/ui-input/ui-input';

@Component({
  selector: 'app-login-page',
  imports: [FormsModule, RouterLink, UiButtonComponent, UiInputComponent],
  templateUrl: './login-page.html',
  styleUrl: './login-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class LoginPage {
  private readonly auth = inject(AuthStore);
  private readonly router = inject(Router);

  readonly email = signal('');
  readonly senha = signal('');
  readonly loading = signal(false);
  readonly erro = signal<string | null>(null);

  async submit(): Promise<void> {
    this.erro.set(null);
    const email = mascararEmail(this.email());
    this.email.set(email);

    if (!isEmailValido(email)) {
      this.erro.set('Informe um e-mail válido (ex.: nome@dominio.com).');
      return;
    }
    if (!this.senha()) {
      this.erro.set('Informe a senha.');
      return;
    }

    this.loading.set(true);
    try {
      await this.auth.login({ email, senha: this.senha() });
      await this.router.navigateByUrl('/grafo');
    } catch (err) {
      this.erro.set(
        safeErrorMessage(err, 'Não foi possível entrar. Tente novamente.', {
          401: 'E-mail ou senha inválidos.',
          403: 'E-mail ou senha inválidos.',
        }),
      );
    } finally {
      this.loading.set(false);
    }
  }
}
