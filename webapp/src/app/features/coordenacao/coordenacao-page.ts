import { ChangeDetectionStrategy, Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { GrafoApi } from '../../core/api/grafo.api';
import { OfertaApi } from '../../core/api/oferta.api';
import { safeErrorMessage } from '../../core/http/safe-error';
import { Aresta, Disciplina, OfertaResponse } from '../../core/models/api.models';
import { SEMESTRE_ATUAL, SEMESTRE_PRESETS, normalizarSemestre } from '../../core/utils/semestre';
import { UiBadgeComponent } from '../../shared/ui/ui-badge/ui-badge';
import { UiButtonComponent } from '../../shared/ui/ui-button/ui-button';
import { UiCardComponent } from '../../shared/ui/ui-card/ui-card';

type AbaCoordenacao = 'ofertas' | 'disciplina' | 'prerequisito';

interface LinhaOferta {
  disciplina: Disciplina;
  ofertada: boolean;
  vagas: number;
  ofertadaOriginal: boolean;
  vagasOriginal: number;
  salvando: boolean;
}

@Component({
  selector: 'app-coordenacao-page',
  imports: [FormsModule, UiBadgeComponent, UiButtonComponent, UiCardComponent],
  templateUrl: './coordenacao-page.html',
  styleUrl: './coordenacao-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CoordenacaoPage implements OnInit {
  private readonly grafoApi = inject(GrafoApi);
  private readonly ofertaApi = inject(OfertaApi);

  readonly aba = signal<AbaCoordenacao>('ofertas');

  readonly disciplinas = signal<Disciplina[]>([]);
  readonly arestas = signal<Aresta[]>([]);
  readonly semestres = signal<string[]>([...SEMESTRE_PRESETS]);
  readonly semestre = signal(SEMESTRE_ATUAL);
  readonly novoSemestre = signal('');
  readonly buscaOferta = signal('');
  readonly linhasOferta = signal<LinhaOferta[]>([]);

  readonly carregando = signal(true);
  readonly carregandoOfertas = signal(false);
  readonly salvandoLote = signal(false);
  readonly erroOferta = signal('');
  readonly sucessoOferta = signal('');

  readonly nomeDisciplina = signal('');
  readonly semestreSugerido = signal(1);
  readonly cargaHoraria = signal(60);
  readonly criandoDisciplina = signal(false);
  readonly erroDisciplina = signal('');
  readonly sucessoDisciplina = signal('');

  readonly preRequisitoId = signal<number | null>(null);
  readonly disciplinaDestinoId = signal<number | null>(null);
  readonly criandoPreReq = signal(false);
  readonly erroPreReq = signal('');
  readonly sucessoPreReq = signal('');

  readonly disciplinasOrdenadas = computed(() =>
    [...this.disciplinas()].sort(
      (a, b) => a.semestreSugerido - b.semestreSugerido || a.nome.localeCompare(b.nome, 'pt-BR'),
    ),
  );

  readonly linhasFiltradas = computed(() => {
    const termo = this.buscaOferta().trim().toLowerCase();
    const linhas = this.linhasOferta();
    if (!termo) {
      return linhas;
    }
    return linhas.filter((l) => l.disciplina.nome.toLowerCase().includes(termo));
  });

  readonly linhasAlteradas = computed(() =>
    this.linhasOferta().filter((l) => this.linhaAlterada(l)),
  );

  readonly totalOfertadas = computed(
    () => this.linhasOferta().filter((l) => l.ofertada).length,
  );

  readonly arestasDetalhadas = computed(() => {
    const mapa = new Map(this.disciplinas().map((d) => [d.id, d]));
    return this.arestas()
      .map((a) => ({
        preRequisitoId: a.preRequisitoId,
        disciplinaId: a.disciplinaId,
        preRequisitoNome: mapa.get(a.preRequisitoId)?.nome ?? `#${a.preRequisitoId}`,
        disciplinaNome: mapa.get(a.disciplinaId)?.nome ?? `#${a.disciplinaId}`,
      }))
      .sort((a, b) => a.disciplinaNome.localeCompare(b.disciplinaNome, 'pt-BR'));
  });

  ngOnInit(): void {
    void this.inicializar();
  }

  async inicializar(): Promise<void> {
    this.carregando.set(true);
    this.erroOferta.set('');
    try {
      const [grafo, semestresApi] = await Promise.all([
        this.grafoApi.getGrafo(),
        this.ofertaApi.listarSemestres().catch(() => []),
      ]);
      this.disciplinas.set(grafo.disciplinas);
      this.arestas.set(grafo.arestas);

      const combinados = Array.from(new Set([...SEMESTRE_PRESETS, ...semestresApi])).sort();
      this.semestres.set(combinados);

      await this.carregarOfertas(this.semestre());
    } catch (err) {
      this.erroOferta.set(safeErrorMessage(err, 'Não foi possível carregar os dados da coordenação.'));
    } finally {
      this.carregando.set(false);
    }
  }

  async onSemestreChange(valor: string): Promise<void> {
    this.semestre.set(valor);
    this.sucessoOferta.set('');
    await this.carregarOfertas(valor);
  }

  async adicionarSemestrePersonalizado(): Promise<void> {
    const normalizado = normalizarSemestre(this.novoSemestre());
    if (!normalizado) {
      this.erroOferta.set('Informe o semestre no formato AAAA.1 ou AAAA.2 (ex.: 2027.1).');
      return;
    }
    this.erroOferta.set('');
    this.semestres.update((lista) =>
      lista.includes(normalizado) ? lista : [...lista, normalizado].sort(),
    );
    this.novoSemestre.set('');
    await this.onSemestreChange(normalizado);
  }

  async carregarOfertas(semestreAlvo: string): Promise<void> {
    this.carregandoOfertas.set(true);
    this.erroOferta.set('');
    try {
      const ofertas = await this.ofertaApi.listar(semestreAlvo);
      this.montarLinhasOferta(ofertas);
    } catch (err) {
      this.montarLinhasOferta([]);
      this.erroOferta.set(safeErrorMessage(err, 'Não foi possível carregar as ofertas do semestre.'));
    } finally {
      this.carregandoOfertas.set(false);
    }
  }

  alternarOfertada(disciplinaId: number, ofertada: boolean): void {
    this.sucessoOferta.set('');
    this.linhasOferta.update((linhas) =>
      linhas.map((linha) => {
        if (linha.disciplina.id !== disciplinaId) {
          return linha;
        }
        const vagas = ofertada && linha.vagas === 0 ? 40 : linha.vagas;
        return { ...linha, ofertada, vagas };
      }),
    );
  }

  atualizarVagas(disciplinaId: number, vagasBruto: number): void {
    const vagas = Number.isFinite(vagasBruto) ? Math.max(0, Math.floor(vagasBruto)) : 0;
    this.sucessoOferta.set('');
    this.linhasOferta.update((linhas) =>
      linhas.map((linha) =>
        linha.disciplina.id === disciplinaId ? { ...linha, vagas } : linha,
      ),
    );
  }

  linhaAlterada(linha: LinhaOferta): boolean {
    return linha.ofertada !== linha.ofertadaOriginal || linha.vagas !== linha.vagasOriginal;
  }

  async salvarLinha(linha: LinhaOferta): Promise<void> {
    this.erroOferta.set('');
    this.sucessoOferta.set('');
    this.marcarSalvandoLinha(linha.disciplina.id, true);
    try {
      const salva = await this.ofertaApi.salvar({
        disciplinaId: linha.disciplina.id,
        semestre: this.semestre(),
        vagas: linha.vagas,
        ofertada: linha.ofertada,
      });
      this.linhasOferta.update((linhas) =>
        linhas.map((item) =>
          item.disciplina.id === linha.disciplina.id
            ? {
                ...item,
                ofertada: salva.ofertada,
                vagas: salva.vagas,
                ofertadaOriginal: salva.ofertada,
                vagasOriginal: salva.vagas,
                salvando: false,
              }
            : item,
        ),
      );
      this.sucessoOferta.set(`Oferta de "${linha.disciplina.nome}" salva para ${this.semestre()}.`);
    } catch (err) {
      this.marcarSalvandoLinha(linha.disciplina.id, false);
      this.erroOferta.set(safeErrorMessage(err, 'Não foi possível salvar a oferta.'));
    }
  }

  async salvarAlteradas(): Promise<void> {
    const pendentes = this.linhasAlteradas();
    if (pendentes.length === 0) {
      return;
    }

    this.salvandoLote.set(true);
    this.erroOferta.set('');
    this.sucessoOferta.set('');
    try {
      for (const linha of pendentes) {
        const salva = await this.ofertaApi.salvar({
          disciplinaId: linha.disciplina.id,
          semestre: this.semestre(),
          vagas: linha.vagas,
          ofertada: linha.ofertada,
        });
        this.linhasOferta.update((linhas) =>
          linhas.map((item) =>
            item.disciplina.id === linha.disciplina.id
              ? {
                  ...item,
                  ofertada: salva.ofertada,
                  vagas: salva.vagas,
                  ofertadaOriginal: salva.ofertada,
                  vagasOriginal: salva.vagas,
                }
              : item,
          ),
        );
      }
      this.sucessoOferta.set(
        `${pendentes.length} oferta(s) atualizada(s) com sucesso para ${this.semestre()}.`,
      );
    } catch (err) {
      this.erroOferta.set(safeErrorMessage(err, 'Não foi possível salvar todas as ofertas alteradas.'));
    } finally {
      this.salvandoLote.set(false);
    }
  }

  async criarDisciplina(): Promise<void> {
    const nome = this.nomeDisciplina().trim();
    const semestreSugerido = Number(this.semestreSugerido());
    const cargaHoraria = Number(this.cargaHoraria());

    if (nome.length < 3) {
      this.erroDisciplina.set('Informe um nome de disciplina com pelo menos 3 caracteres.');
      return;
    }
    if (!Number.isInteger(semestreSugerido) || semestreSugerido < 1 || semestreSugerido > 12) {
      this.erroDisciplina.set('O semestre sugerido deve estar entre 1 e 12.');
      return;
    }
    if (!Number.isInteger(cargaHoraria) || cargaHoraria < 15) {
      this.erroDisciplina.set('A carga horária deve ser um número inteiro de pelo menos 15 horas.');
      return;
    }

    this.criandoDisciplina.set(true);
    this.erroDisciplina.set('');
    this.sucessoDisciplina.set('');
    try {
      const criada = await this.grafoApi.criarDisciplina({
        nome,
        semestreSugerido,
        cargaHoraria,
      });
      this.disciplinas.update((lista) => [...lista, criada]);
      await this.carregarOfertas(this.semestre());
      this.nomeDisciplina.set('');
      this.sucessoDisciplina.set(`Disciplina "${criada.nome}" cadastrada com sucesso.`);
    } catch (err) {
      this.erroDisciplina.set(safeErrorMessage(err, 'Não foi possível cadastrar a disciplina.'));
    } finally {
      this.criandoDisciplina.set(false);
    }
  }

  async criarPreRequisito(): Promise<void> {
    const preReq = this.preRequisitoId();
    const destino = this.disciplinaDestinoId();

    if (preReq === null || destino === null) {
      this.erroPreReq.set('Selecione o pré-requisito e a disciplina dependente.');
      return;
    }
    if (preReq === destino) {
      this.erroPreReq.set('Uma disciplina não pode ser pré-requisito de si mesma.');
      return;
    }

    this.criandoPreReq.set(true);
    this.erroPreReq.set('');
    this.sucessoPreReq.set('');
    try {
      const criado = await this.grafoApi.criarPreRequisito({
        preRequisitoId: preReq,
        disciplinaId: destino,
      });
      this.arestas.update((lista) => [
        ...lista,
        { preRequisitoId: criado.preRequisitoId, disciplinaId: criado.disciplinaId },
      ]);
      this.sucessoPreReq.set('Pré-requisito adicionado com sucesso ao grafo curricular.');
    } catch (err) {
      this.erroPreReq.set(
        safeErrorMessage(err, 'Não foi possível adicionar o pré-requisito (verifique ciclos).'),
      );
    } finally {
      this.criandoPreReq.set(false);
    }
  }

  private montarLinhasOferta(ofertas: OfertaResponse[]): void {
    const porDisciplina = new Map(ofertas.map((o) => [o.disciplinaId, o]));
    const linhas: LinhaOferta[] = this.disciplinasOrdenadas().map((disciplina) => {
      const existente = porDisciplina.get(disciplina.id);
      const ofertada = existente?.ofertada ?? false;
      const vagas = existente?.vagas ?? 0;
      return {
        disciplina,
        ofertada,
        vagas,
        ofertadaOriginal: ofertada,
        vagasOriginal: vagas,
        salvando: false,
      };
    });
    this.linhasOferta.set(linhas);
  }

  private marcarSalvandoLinha(disciplinaId: number, salvando: boolean): void {
    this.linhasOferta.update((linhas) =>
      linhas.map((item) =>
        item.disciplina.id === disciplinaId ? { ...item, salvando } : item,
      ),
    );
  }
}
