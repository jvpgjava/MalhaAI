import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { AuthStore } from '../../core/auth/auth.store';
import { safeErrorMessage } from '../../core/http/safe-error';
import { UiButtonComponent } from '../../shared/ui/ui-button/ui-button';
import { UiInputComponent, isEmailValido, mascararEmail } from '../../shared/ui/ui-input/ui-input';

@Component({
  selector: 'app-cadastro-page',
  imports: [FormsModule, RouterLink, UiButtonComponent, UiInputComponent],
  templateUrl: './cadastro-page.html',
  styleUrl: './cadastro-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CadastroPage {
  private readonly auth = inject(AuthStore);
  private readonly router = inject(Router);

  readonly nome = signal('');
  readonly email = signal('');
  readonly senha = signal('');
  readonly confirmarSenha = signal('');
  readonly loading = signal(false);
  readonly erro = signal<string | null>(null);

  async submit(): Promise<void> {
    this.erro.set(null);
    const email = mascararEmail(this.email());
    this.email.set(email);

    if (!isEmailValido(email)) {
      this.erro.set('Informe um e-mail válido.');
      return;
    }
    if (this.senha().length < 6) {
      this.erro.set('A senha deve ter pelo menos 6 caracteres.');
      return;
    }
    if (this.senha() !== this.confirmarSenha()) {
      this.erro.set('As senhas não conferem.');
      return;
    }

    this.loading.set(true);
    try {
      await this.auth.cadastro(
        { email, senha: this.senha(), papel: 'ALUNO' },
        this.nome().trim() || undefined,
      );
      await this.router.navigateByUrl('/grafo');
    } catch (err) {
      this.erro.set(
        safeErrorMessage(err, 'Não foi possível criar a conta.', {
          409: 'Não foi possível concluir o cadastro com este e-mail.',
        }),
      );
    } finally {
      this.loading.set(false);
    }
  }
}
