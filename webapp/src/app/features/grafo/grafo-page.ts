import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { A11yStore } from '../../core/a11y/a11y.store';
import { GrafoApi } from '../../core/api/grafo.api';
import { OfertaApi } from '../../core/api/oferta.api';
import { ProgressoApi } from '../../core/api/progresso.api';
import { safeErrorMessage } from '../../core/http/safe-error';
import { Aresta, Disciplina, ModoOrientacao, OrientacaoResponse } from '../../core/models/api.models';
import { SEMESTRE_ATUAL, SEMESTRE_PRESETS, normalizarSemestre } from '../../core/utils/semestre';
import { limparTextoIa } from '../../core/utils/texto-ia';
import { UiBadgeComponent } from '../../shared/ui/ui-badge/ui-badge';
import { UiButtonComponent } from '../../shared/ui/ui-button/ui-button';
import { UiCardComponent } from '../../shared/ui/ui-card/ui-card';
import { UiModalComponent } from '../../shared/ui/ui-modal/ui-modal';
import { GrafoMapaComponent } from './components/grafo-mapa/grafo-mapa';

@Component({
  selector: 'app-grafo-page',
  imports: [
    FormsModule,
    GrafoMapaComponent,
    UiCardComponent,
    UiButtonComponent,
    UiModalComponent,
    UiBadgeComponent,
  ],
  templateUrl: './grafo-page.html',
  styleUrl: './grafo-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class GrafoPage implements OnInit {
  private readonly grafoApi = inject(GrafoApi);
  private readonly progressoApi = inject(ProgressoApi);
  private readonly ofertaApi = inject(OfertaApi);
  readonly a11y = inject(A11yStore);

  readonly selecionada = signal<Disciplina | null>(null);
  readonly reprovadas = signal<Set<number>>(new Set());
  readonly explicacao = signal<string | null>(null);
  readonly explicacaoLoading = signal(false);
  readonly explicacaoErro = signal<string | null>(null);
  private explicacaoRequestId = 0;

  readonly disciplinas = signal<Disciplina[]>([]);
  readonly arestas = signal<Aresta[]>([]);
  readonly criticoBaseIds = signal<number[]>([]);
  readonly caminhoCriticoIds = signal<number[]>([]);
  readonly concluidasIds = signal<number[]>([]);
  readonly ofertadasIds = signal<number[]>([]);
  readonly rotaSemestre = signal<number[]>([]);
  readonly totalBase = signal(0);
  readonly loading = signal(true);
  readonly erro = signal<string | null>(null);

  readonly semestreInput = signal(SEMESTRE_ATUAL);
  readonly semestre = signal(SEMESTRE_ATUAL);
  readonly semestresOpcoes = signal<string[]>([...SEMESTRE_PRESETS]);
  readonly modoBusca = signal<ModoOrientacao>('INICIANTE');
  readonly prioridadeId = signal<number | null>(null);
  readonly buscando = signal(false);
  readonly orientacao = signal<OrientacaoResponse | null>(null);
  readonly orientacaoErro = signal<string | null>(null);

  readonly prioridadesOptions = computed(() =>
    [...this.disciplinas()]
      .filter((d) => !this.concluidasIds().includes(d.id))
      .sort((a, b) => a.nome.localeCompare(b.nome)),
  );

  readonly totalExibido = computed(() => {
    const base = this.totalBase();
    const criticos = new Set(this.criticoBaseIds());
    let extra = 0;
    for (const id of this.reprovadas()) {
      if (criticos.has(id)) {
        extra += 1;
      }
    }
    return base + extra;
  });

  readonly selecionadaReprovada = computed(() => {
    const atual = this.selecionada();
    return atual ? this.reprovadas().has(atual.id) : false;
  });

  readonly semestresAcessiveis = computed(() => {
    const mapa = new Map<number, Disciplina[]>();
    for (const d of this.disciplinas()) {
      const lista = mapa.get(d.semestreSugerido) ?? [];
      lista.push(d);
      mapa.set(d.semestreSugerido, lista);
    }
    return [...mapa.entries()]
      .sort((a, b) => a[0] - b[0])
      .map(([semestre, itens]) => ({
        semestre,
        disciplinas: [...itens].sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR')),
      }));
  });

  ouvirOrientacao(): void {
    const o = this.orientacao();
    if (!o) {
      return;
    }
    if (this.a11y.lendo()) {
      this.a11y.pararLeitura();
      return;
    }
    const partes: string[] = [];
    if (o.primeiraDisciplinaNome) {
      partes.push(`Comece por ${o.primeiraDisciplinaNome}.`);
    }
    if (o.orientacao.resumo) {
      partes.push(o.orientacao.resumo);
    }
    o.orientacao.disciplinas.forEach((d, i) => {
      partes.push(`Etapa ${i + 1}: ${d.nome}. ${d.porqueNessaOrdem}. ${d.sobre}.`);
    });
    this.a11y.lerTexto(partes.join(' '));
  }

  ouvirExplicacao(): void {
    const texto = this.explicacao();
    if (!texto) {
      return;
    }
    if (this.a11y.lendo()) {
      this.a11y.pararLeitura();
      return;
    }
    this.a11y.lerTexto(texto);
  }

  async ngOnInit(): Promise<void> {
    try {
      const semestres = await this.ofertaApi.listarSemestres();
      if (semestres.length) {
        this.semestresOpcoes.set([...new Set([...SEMESTRE_PRESETS, ...semestres])].sort());
      }
    } catch {
    }
    await this.reload();
  }

  onSelecionar(disciplina: Disciplina): void {
    this.selecionada.set(disciplina);
    this.explicacao.set(null);
    this.explicacaoErro.set(null);
  }

  fecharDetalhe(): void {
    this.selecionada.set(null);
    this.explicacao.set(null);
    this.explicacaoErro.set(null);
  }

  onSemestreChange(event: Event): void {
    this.semestreInput.set((event.target as HTMLInputElement).value);
  }

  onModoChange(modo: ModoOrientacao): void {
    this.modoBusca.set(modo);
    if (modo === 'INICIANTE') {
      this.prioridadeId.set(null);
    }
  }

  onPrioridadeChange(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    const id = Number(value);
    this.prioridadeId.set(Number.isFinite(id) && value !== '' ? id : null);
  }

  async aplicarSemestre(): Promise<void> {
    const canon = normalizarSemestre(this.semestreInput());
    if (!canon) {
      this.erro.set('Semestre inválido. Use 2026.1 ou 2026/1.');
      return;
    }
    this.erro.set(null);
    this.orientacaoErro.set(null);
    this.semestre.set(canon);
    this.semestreInput.set(canon);
    this.orientacao.set(null);
    this.rotaSemestre.set([]);
    this.caminhoCriticoIds.set([]);
    try {
      const ofertas = await this.ofertaApi.listar(canon);
      const concluidas = new Set(this.concluidasIds());
      this.ofertadasIds.set(
        ofertas
          .filter((o) => o.ofertada && !concluidas.has(Number(o.disciplinaId)))
          .map((o) => Number(o.disciplinaId)),
      );
    } catch (err) {
      this.erro.set(safeErrorMessage(err, 'Não foi possível carregar as ofertas do semestre.'));
    }
  }

  async buscarMelhorCaminho(): Promise<void> {
    const canon = normalizarSemestre(this.semestreInput()) ?? this.semestre();
    if (!normalizarSemestre(canon)) {
      this.orientacaoErro.set('Informe um semestre válido (ex.: 2026.1).');
      return;
    }
    if (this.modoBusca() === 'PRIORIDADE' && this.prioridadeId() === null) {
      this.orientacaoErro.set('Escolha a disciplina prioritária.');
      return;
    }

    this.buscando.set(true);
    this.erro.set(null);
    this.orientacaoErro.set(null);
    this.orientacao.set(null);
    this.rotaSemestre.set([]);
    this.caminhoCriticoIds.set([]);
    this.ofertadasIds.set([]);
    this.selecionada.set(null);
    this.explicacao.set(null);
    this.explicacaoErro.set(null);

    try {
      this.semestre.set(canon);
      const res = await this.grafoApi.orientar({
        semestre: canon,
        destinoPrioridadeId: this.modoBusca() === 'PRIORIDADE' ? this.prioridadeId() : null,
      });
      this.orientacao.set({
        ...res,
        orientacao: {
          ...res.orientacao,
          resumo: limparTextoIa(res.orientacao.resumo),
          disciplinas: res.orientacao.disciplinas.map((d) => ({
            ...d,
            porqueNessaOrdem: limparTextoIa(d.porqueNessaOrdem),
            sobre: limparTextoIa(d.sobre),
          })),
          proximosPassos: res.orientacao.proximosPassos.map((p) => limparTextoIa(p)),
          alertas: res.orientacao.alertas.map((a) => limparTextoIa(a)),
        },
      });
      this.rotaSemestre.set(res.caminhoIds.map(Number));
      this.caminhoCriticoIds.set(res.caminhoIds.map(Number));
      this.ofertadasIds.set(res.proximasOfertadasIds.map(Number));
      try {
        const ofertas = await this.ofertaApi.listar(canon);
        const concluidas = new Set(this.concluidasIds());
        this.ofertadasIds.set(
          ofertas
            .filter((o) => o.ofertada && !concluidas.has(Number(o.disciplinaId)))
            .map((o) => Number(o.disciplinaId)),
        );
      } catch {
      }
    } catch (err) {
      this.orientacaoErro.set(
        safeErrorMessage(err, 'Não foi possível montar o trajeto agora. Tente novamente em instantes.', {
          503: 'A análise inteligente está temporariamente indisponível. Tente novamente em instantes.',
        }),
      );
    } finally {
      this.buscando.set(false);
    }
  }

  async carregarExplicacao(): Promise<void> {
    const disc = this.selecionada();
    if (!disc) {
      return;
    }
    const requestId = ++this.explicacaoRequestId;
    this.explicacaoLoading.set(true);
    this.explicacaoErro.set(null);
    try {
      const res = await this.grafoApi.getExplicacao(disc.id, this.semestre());
      if (requestId !== this.explicacaoRequestId) {
        return;
      }
      this.explicacao.set(limparTextoIa(res.explicacao));
    } catch (err) {
      if (requestId !== this.explicacaoRequestId) {
        return;
      }
      this.explicacaoErro.set(
        safeErrorMessage(err, 'Não foi possível obter a explicação.'),
      );
    } finally {
      if (requestId === this.explicacaoRequestId) {
        this.explicacaoLoading.set(false);
      }
    }
  }

  alternarReprovacao(): void {
    const disc = this.selecionada();
    if (!disc) {
      return;
    }
    this.reprovadas.update((set) => {
      const next = new Set(set);
      if (next.has(disc.id)) {
        next.delete(disc.id);
      } else {
        next.add(disc.id);
      }
      return next;
    });
  }

  limparSimulacao(): void {
    this.reprovadas.set(new Set());
  }

  resetarGrafo(): void {
    this.orientacao.set(null);
    this.orientacaoErro.set(null);
    this.erro.set(null);
    this.rotaSemestre.set([]);
    this.caminhoCriticoIds.set([]);
    this.ofertadasIds.set([]);
    this.selecionada.set(null);
    this.explicacao.set(null);
    this.explicacaoErro.set(null);
    this.reprovadas.set(new Set());
  }

  async reload(): Promise<void> {
    this.loading.set(true);
    this.erro.set(null);
    try {
      const [grafo, critico, progresso] = await Promise.all([
        this.grafoApi.getGrafo(),
        this.grafoApi.getCaminhoCritico(undefined, true),
        this.progressoApi.obter(),
      ]);

      this.disciplinas.set(grafo.disciplinas);
      this.arestas.set(grafo.arestas);

      const criticos = critico.caminhoCriticoIds.map(Number);
      this.criticoBaseIds.set(criticos);
      this.totalBase.set(critico.totalSemestres);

      const concluidas = new Set(progresso.disciplinasConcluidas.map(Number));
      this.concluidasIds.set([...concluidas]);
    } catch (err) {
      this.erro.set(
        safeErrorMessage(err, 'Não foi possível carregar o grafo curricular. Tente novamente.'),
      );
    } finally {
      this.loading.set(false);
    }
  }
}
