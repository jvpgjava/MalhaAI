import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { AdminApi } from '../../core/api/admin.api';
import { PAPEIS, Papel, labelPapel } from '../../core/auth/auth.models';
import { safeErrorMessage } from '../../core/http/safe-error';
import { AdminUsuarioResponse } from '../../core/models/api.models';
import { BadgeTone, UiBadgeComponent } from '../../shared/ui/ui-badge/ui-badge';
import { UiButtonComponent } from '../../shared/ui/ui-button/ui-button';
import { UiCardComponent } from '../../shared/ui/ui-card/ui-card';
import { UiInputComponent } from '../../shared/ui/ui-input/ui-input';

@Component({
  selector: 'app-admin-page',
  imports: [FormsModule, UiBadgeComponent, UiButtonComponent, UiCardComponent, UiInputComponent],
  templateUrl: './admin-page.html',
  styleUrl: './admin-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AdminPage implements OnInit {
  private readonly adminApi = inject(AdminApi);

  readonly papeis = PAPEIS;

  readonly usuarios = signal<AdminUsuarioResponse[]>([]);
  readonly carregando = signal(true);
  readonly erroLista = signal('');

  readonly busca = signal('');
  readonly filtroPapel = signal<Papel | 'TODOS'>('TODOS');

  readonly email = signal('');
  readonly senha = signal('');
  readonly papel = signal<Papel>('ALUNO');
  readonly criando = signal(false);
  readonly erroCriacao = signal('');
  readonly sucessoCriacao = signal('');

  readonly usuariosFiltrados = computed(() => {
    const termo = this.busca().trim().toLowerCase();
    const papelSelecionado = this.filtroPapel();
    return this.usuarios().filter((u) => {
      const okPapel = papelSelecionado === 'TODOS' || u.papel === papelSelecionado;
      const okBusca =
        !termo ||
        u.email.toLowerCase().includes(termo) ||
        u.usuarioId.toLowerCase().includes(termo);
      return okPapel && okBusca;
    });
  });

  ngOnInit(): void {
    void this.carregarUsuarios();
  }

  async carregarUsuarios(): Promise<void> {
    this.carregando.set(true);
    this.erroLista.set('');
    try {
      const lista = await this.adminApi.listarUsuarios();
      this.usuarios.set(
        [...lista].sort((a, b) => a.email.localeCompare(b.email, 'pt-BR')),
      );
    } catch (err) {
      this.erroLista.set(safeErrorMessage(err, 'Não foi possível carregar a lista de contas.'));
    } finally {
      this.carregando.set(false);
    }
  }

  async criarUsuario(): Promise<void> {
    const emailLimpo = this.email().trim().toLowerCase();
    const senhaValor = this.senha();

    if (!emailLimpo || !emailLimpo.includes('@')) {
      this.erroCriacao.set('Informe um e-mail válido.');
      return;
    }
    if (senhaValor.length < 8) {
      this.erroCriacao.set('A senha deve ter pelo menos 8 caracteres.');
      return;
    }

    this.criando.set(true);
    this.erroCriacao.set('');
    this.sucessoCriacao.set('');
    try {
      const criado = await this.adminApi.criarUsuario({
        email: emailLimpo,
        senha: senhaValor,
        papel: this.papel(),
      });
      this.usuarios.update((lista) =>
        [...lista, criado].sort((a, b) => a.email.localeCompare(b.email, 'pt-BR')),
      );
      this.email.set('');
      this.senha.set('');
      this.sucessoCriacao.set(
        `Conta "${criado.email}" (${labelPapel(criado.papel)}) criada com sucesso.`,
      );
    } catch (err) {
      this.erroCriacao.set(
        safeErrorMessage(err, 'Não foi possível criar a conta.', {
          409: 'Já existe um usuário cadastrado com este e-mail.',
        }),
      );
    } finally {
      this.criando.set(false);
    }
  }

  nomePapel(papel: Papel): string {
    return labelPapel(papel);
  }

  tonePapel(papel: Papel): BadgeTone {
    switch (papel) {
      case 'DEV':
        return 'accent';
      case 'COORDENACAO':
        return 'warn';
      case 'PROFESSOR':
        return 'success';
      default:
        return 'primary';
    }
  }
}
