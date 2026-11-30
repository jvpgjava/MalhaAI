import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { GrafoApi } from '../../core/api/grafo.api';
import { OfertaApi } from '../../core/api/oferta.api';
import { ProgressoApi } from '../../core/api/progresso.api';
import { safeErrorMessage } from '../../core/http/safe-error';
import { Aresta, Disciplina } from '../../core/models/api.models';
import { SEMESTRE_ATUAL, SEMESTRE_PRESETS } from '../../core/utils/semestre';
import { UiBadgeComponent } from '../../shared/ui/ui-badge/ui-badge';
import { UiButtonComponent } from '../../shared/ui/ui-button/ui-button';
import { UiCardComponent } from '../../shared/ui/ui-card/ui-card';
import { GrafoMapaComponent } from '../grafo/components/grafo-mapa/grafo-mapa';

@Component({
  selector: 'app-eletiva-page',
  imports: [
    FormsModule,
    UiBadgeComponent,
    UiButtonComponent,
    UiCardComponent,
    GrafoMapaComponent,
  ],
  templateUrl: './eletiva-page.html',
  styleUrl: './eletiva-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class EletivaPage implements OnInit {
  private readonly grafoApi = inject(GrafoApi);
  private readonly ofertaApi = inject(OfertaApi);
  private readonly progressoApi = inject(ProgressoApi);

  readonly disciplinas = signal<Disciplina[]>([]);
  readonly arestas = signal<Aresta[]>([]);
  readonly concluidasIds = signal<number[]>([]);
  readonly ofertadasIds = signal<number[]>([]);
  readonly semestres = signal<string[]>([...SEMESTRE_PRESETS]);
  readonly semestre = signal(SEMESTRE_ATUAL);
  readonly origemId = signal<number | null>(null);
  readonly destinoId = signal<number | null>(null);
  readonly rotaIds = signal<number[]>([]);
  readonly selecionada = signal<Disciplina | null>(null);

  readonly carregando = signal(true);
  readonly calculando = signal(false);
  readonly erro = signal('');
  readonly aviso = signal('');

  readonly disciplinasOrdenadas = computed(() =>
    [...this.disciplinas()].sort(
      (a, b) => a.semestreSugerido - b.semestreSugerido || a.nome.localeCompare(b.nome, 'pt-BR'),
    ),
  );

  readonly concluidasSet = computed(() => new Set(this.concluidasIds()));
  readonly ofertadasSet = computed(() => new Set(this.ofertadasIds()));

  readonly rotaDisciplinas = computed(() => {
    const mapa = new Map(this.disciplinas().map((d) => [d.id, d]));
    return this.rotaIds()
      .map((id) => mapa.get(id))
      .filter((d): d is Disciplina => d !== undefined);
  });

  readonly cargaHorariaRota = computed(() =>
    this.rotaDisciplinas().reduce((acc, d) => acc + d.cargaHoraria, 0),
  );

  ngOnInit(): void {
    void this.carregarDadosIniciais();
  }

  async carregarDadosIniciais(): Promise<void> {
    this.carregando.set(true);
    this.erro.set('');
    try {
      const [grafo, semestresApi, progresso] = await Promise.all([
        this.grafoApi.getGrafo(),
        this.ofertaApi.listarSemestres().catch(() => []),
        this.progressoApi.obter().catch(() => ({ usuarioId: '', disciplinasConcluidas: [] })),
      ]);

      this.disciplinas.set(grafo.disciplinas);
      this.arestas.set(grafo.arestas);
      this.concluidasIds.set(progresso.disciplinasConcluidas);

      const combinados = Array.from(new Set([...SEMESTRE_PRESETS, ...semestresApi])).sort();
      this.semestres.set(combinados);

      if (grafo.disciplinas.length > 0 && this.destinoId() === null) {
        const ultimoSemestre = [...grafo.disciplinas].sort(
          (a, b) => b.semestreSugerido - a.semestreSugerido,
        )[0];
        this.destinoId.set(ultimoSemestre.id);
      }
    } catch (err) {
      this.erro.set(safeErrorMessage(err, 'Não foi possível carregar a matriz curricular.'));
    } finally {
      this.carregando.set(false);
    }
  }

  async onSemestreChange(novoSemestre: string): Promise<void> {
    this.semestre.set(novoSemestre);
    if (this.rotaIds().length > 0 && this.destinoId() !== null) {
      await this.calcularCaminho();
    }
  }

  async calcularCaminho(): Promise<void> {
    const destino = this.destinoId();
    if (destino === null) {
      this.erro.set('Selecione uma disciplina de destino.');
      return;
    }

    this.calculando.set(true);
    this.erro.set('');
    this.aviso.set('');

    try {
      const origem = this.origemId() ?? undefined;
      const [resposta] = await Promise.all([
        this.grafoApi.getCaminho(destino, origem, this.semestre()),
        this.carregarOfertas(),
      ]);
      this.rotaIds.set(resposta.caminho);
      if (resposta.caminho.length === 0) {
        this.aviso.set('Nenhum caminho disponível encontrado para a combinação selecionada.');
      }
    } catch (err) {
      this.rotaIds.set([]);
      this.erro.set(safeErrorMessage(err, 'Não foi possível calcular o caminho mínimo.'));
    } finally {
      this.calculando.set(false);
    }
  }

  limparRota(): void {
    this.rotaIds.set([]);
    this.ofertadasIds.set([]);
    this.selecionada.set(null);
    this.aviso.set('');
    this.erro.set('');
  }

  onSelecionarNo(disciplina: Disciplina): void {
    this.selecionada.set(disciplina);
  }

  definirComoDestino(disciplina: Disciplina): void {
    this.destinoId.set(disciplina.id);
    void this.calcularCaminho();
  }

  private async carregarOfertas(): Promise<void> {
    try {
      const ofertas = await this.ofertaApi.listar(this.semestre());
      this.ofertadasIds.set(
        ofertas.filter((o) => o.ofertada && o.vagas > 0).map((o) => o.disciplinaId),
      );
    } catch {
      this.ofertadasIds.set([]);
    }
  }
}
