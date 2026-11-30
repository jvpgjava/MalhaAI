import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { GrafoApi } from '../../core/api/grafo.api';
import { ProgressoApi } from '../../core/api/progresso.api';
import { safeErrorMessage } from '../../core/http/safe-error';
import { Disciplina } from '../../core/models/api.models';
import { UiBadgeComponent } from '../../shared/ui/ui-badge/ui-badge';
import { UiButtonComponent } from '../../shared/ui/ui-button/ui-button';
import { UiCardComponent } from '../../shared/ui/ui-card/ui-card';
import {
  GrupoSemestre,
  agruparDisciplinasPorSemestre,
  calcularResumoProgresso,
} from './progresso.utils';

@Component({
  selector: 'app-progresso-page',
  imports: [FormsModule, UiBadgeComponent, UiButtonComponent, UiCardComponent],
  templateUrl: './progresso-page.html',
  styleUrl: './progresso-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProgressoPage implements OnInit {
  private readonly grafoApi = inject(GrafoApi);
  private readonly progressoApi = inject(ProgressoApi);

  readonly disciplinas = signal<Disciplina[]>([]);
  readonly selecionadas = signal<Set<number>>(new Set());
  readonly salvas = signal<Set<number>>(new Set());
  readonly filtro = signal('');
  readonly carregando = signal(true);
  readonly salvando = signal(false);
  readonly erro = signal('');
  readonly sucesso = signal('');

  readonly grupos = computed<GrupoSemestre[]>(() =>
    agruparDisciplinasPorSemestre(this.disciplinas(), this.selecionadas(), this.filtro()),
  );

  readonly resumo = computed(() =>
    calcularResumoProgresso(this.disciplinas(), this.selecionadas()),
  );

  readonly temAlteracoes = computed(() => {
    const atual = this.selecionadas();
    const original = this.salvas();
    if (atual.size !== original.size) {
      return true;
    }
    for (const id of atual) {
      if (!original.has(id)) {
        return true;
      }
    }
    return false;
  });

  ngOnInit(): void {
    void this.carregar();
  }

  async carregar(): Promise<void> {
    this.carregando.set(true);
    this.erro.set('');
    try {
      const [grafo, progresso] = await Promise.all([
        this.grafoApi.getGrafo(),
        this.progressoApi.obter(),
      ]);
      this.disciplinas.set(grafo.disciplinas);
      const ids = new Set(progresso.disciplinasConcluidas);
      this.selecionadas.set(new Set(ids));
      this.salvas.set(new Set(ids));
    } catch (err) {
      this.erro.set(safeErrorMessage(err, 'Não foi possível carregar seu progresso acadêmico.'));
    } finally {
      this.carregando.set(false);
    }
  }

  alternarDisciplina(id: number): void {
    this.sucesso.set('');
    this.selecionadas.update((atual) => {
      const proximo = new Set(atual);
      if (proximo.has(id)) {
        proximo.delete(id);
      } else {
        proximo.add(id);
      }
      return proximo;
    });
  }

  alternarSemestre(grupo: GrupoSemestre): void {
    this.sucesso.set('');
    this.selecionadas.update((atual) => {
      const proximo = new Set(atual);
      if (grupo.todasConcluidas) {
        for (const disciplina of grupo.disciplinas) {
          proximo.delete(disciplina.id);
        }
      } else {
        for (const disciplina of grupo.disciplinas) {
          proximo.add(disciplina.id);
        }
      }
      return proximo;
    });
  }

  limparTudo(): void {
    this.sucesso.set('');
    this.selecionadas.set(new Set());
  }

  async salvar(): Promise<void> {
    this.salvando.set(true);
    this.erro.set('');
    this.sucesso.set('');
    try {
      const idsOrdenados = [...this.selecionadas()].sort((a, b) => a - b);
      const resposta = await this.progressoApi.salvar(idsOrdenados);
      const confirmado = new Set(resposta.disciplinasConcluidas);
      this.selecionadas.set(new Set(confirmado));
      this.salvas.set(new Set(confirmado));
      this.sucesso.set(
        `Progresso salvo com ${confirmado.size} disciplina(s) concluída(s).`,
      );
    } catch (err) {
      this.erro.set(safeErrorMessage(err, 'Não foi possível salvar seu progresso.'));
    } finally {
      this.salvando.set(false);
    }
  }
}
