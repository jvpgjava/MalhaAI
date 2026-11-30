import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { GrafoApi } from '../../core/api/grafo.api';
import { OfertaApi } from '../../core/api/oferta.api';
import { ReaApi } from '../../core/api/rea.api';
import { safeErrorMessage } from '../../core/http/safe-error';
import { Disciplina, ElegibilidadeRea, MotivoRea } from '../../core/models/api.models';
import { SEMESTRE_ATUAL, SEMESTRE_PRESETS } from '../../core/utils/semestre';
import { BadgeTone, UiBadgeComponent } from '../../shared/ui/ui-badge/ui-badge';
import { UiButtonComponent } from '../../shared/ui/ui-button/ui-button';
import { UiCardComponent } from '../../shared/ui/ui-card/ui-card';
import { UiModalComponent } from '../../shared/ui/ui-modal/ui-modal';

export interface ItemReaDetalhado {
  disciplinaId: number;
  nome: string;
  semestreSugerido: number | null;
  cargaHoraria: number | null;
  motivo: MotivoRea;
  motivoLabel: string;
  motivoDescricao: string;
  tone: BadgeTone;
}

@Component({
  selector: 'app-rea-page',
  imports: [FormsModule, UiBadgeComponent, UiButtonComponent, UiCardComponent, UiModalComponent],
  templateUrl: './rea-page.html',
  styleUrl: './rea-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ReaPage implements OnInit {
  private readonly grafoApi = inject(GrafoApi);
  private readonly ofertaApi = inject(OfertaApi);
  private readonly reaApi = inject(ReaApi);

  readonly disciplinas = signal<Disciplina[]>([]);
  readonly elegiveis = signal<ElegibilidadeRea[]>([]);
  readonly semestres = signal<string[]>([...SEMESTRE_PRESETS]);
  readonly semestre = signal(SEMESTRE_ATUAL);
  readonly carregando = signal(true);
  readonly erro = signal('');
  readonly modalRegrasAberto = signal(false);

  readonly itensDetalhados = computed<ItemReaDetalhado[]>(() => {
    const mapa = new Map(this.disciplinas().map((d) => [d.id, d]));
    return this.elegiveis().map((item) => {
      const disc = mapa.get(item.disciplinaId);
      const naoOfertada = item.motivo === 'NAO_OFERTADA';
      return {
        disciplinaId: item.disciplinaId,
        nome: disc?.nome ?? `Disciplina #${item.disciplinaId}`,
        semestreSugerido: disc?.semestreSugerido ?? null,
        cargaHoraria: disc?.cargaHoraria ?? null,
        motivo: item.motivo,
        motivoLabel: naoOfertada ? 'Não ofertada' : 'Conflito de horário',
        motivoDescricao: naoOfertada
          ? 'Você cumpriu os pré-requisitos, mas a disciplina não está ofertada neste semestre.'
          : 'Você cumpriu os pré-requisitos, mas há conflito de horário com outra oferta ativa.',
        tone: naoOfertada ? 'warn' : 'danger',
      };
    });
  });

  ngOnInit(): void {
    void this.inicializar();
  }

  async inicializar(): Promise<void> {
    this.carregando.set(true);
    this.erro.set('');
    try {
      const [grafo, semestresApi] = await Promise.all([
        this.grafoApi.getGrafo(),
        this.ofertaApi.listarSemestres().catch(() => []),
      ]);
      this.disciplinas.set(grafo.disciplinas);
      const combinados = Array.from(new Set([...SEMESTRE_PRESETS, ...semestresApi])).sort();
      this.semestres.set(combinados);
      await this.carregarElegibilidade();
    } catch (err) {
      this.erro.set(safeErrorMessage(err, 'Não foi possível carregar os dados de REA.'));
      this.carregando.set(false);
    }
  }

  async onSemestreChange(novoSemestre: string): Promise<void> {
    this.semestre.set(novoSemestre);
    await this.carregarElegibilidade();
  }

  async carregarElegibilidade(): Promise<void> {
    this.carregando.set(true);
    this.erro.set('');
    try {
      const lista = await this.reaApi.listar(this.semestre());
      this.elegiveis.set(lista);
    } catch (err) {
      this.elegiveis.set([]);
      this.erro.set(safeErrorMessage(err, 'Não foi possível verificar sua elegibilidade ao REA.'));
    } finally {
      this.carregando.set(false);
    }
  }

  abrirRegras(): void {
    this.modalRegrasAberto.set(true);
  }

  fecharRegras(): void {
    this.modalRegrasAberto.set(false);
  }
}
