import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { A11yStore } from '../../core/a11y/a11y.store';
import { NormasApi } from '../../core/api/normas.api';
import { AuthStore } from '../../core/auth/auth.store';
import { safeErrorMessage } from '../../core/http/safe-error';
import { FonteDocumento } from '../../core/models/api.models';
import { limparTextoIa } from '../../core/utils/texto-ia';
import { UiBadgeComponent } from '../../shared/ui/ui-badge/ui-badge';
import { UiButtonComponent } from '../../shared/ui/ui-button/ui-button';
import { UiCardComponent } from '../../shared/ui/ui-card/ui-card';

interface ConsultaHistorico {
  id: number;
  pergunta: string;
  resposta: string;
  fontes: FonteDocumento[];
}

const SUGESTOES_PERGUNTAS: readonly string[] = [
  'Quais são os critérios para solicitar REA?',
  'Como funciona o trancamento de matrícula ou de disciplina?',
  'Qual a frequência mínima exigida para aprovação?',
  'Quando posso solicitar quebra de pré-requisito?',
];

@Component({
  selector: 'app-normas-page',
  imports: [FormsModule, UiBadgeComponent, UiButtonComponent, UiCardComponent],
  templateUrl: './normas-page.html',
  styleUrl: './normas-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class NormasPage {
  private readonly normasApi = inject(NormasApi);
  private readonly auth = inject(AuthStore);
  readonly a11y = inject(A11yStore);

  readonly sugestoes = SUGESTOES_PERGUNTAS;
  readonly canIndexar = this.auth.canIndexarDocumentos;

  readonly pergunta = signal('');
  readonly consultando = signal(false);
  readonly erro = signal('');
  readonly historico = signal<ConsultaHistorico[]>([]);

  readonly indexando = signal(false);
  readonly erroIndexacao = signal('');
  readonly resultadoIndexacao = signal('');

  private proximoId = 1;

  usarSugestao(texto: string): void {
    this.pergunta.set(texto);
    void this.enviarPergunta();
  }

  async enviarPergunta(): Promise<void> {
    const texto = this.pergunta().trim();
    if (texto.length < 3) {
      this.erro.set('Digite uma pergunta com pelo menos 3 caracteres.');
      return;
    }

    this.consultando.set(true);
    this.erro.set('');

    try {
      const resposta = await this.normasApi.perguntar(texto);
      const item: ConsultaHistorico = {
        id: this.proximoId++,
        pergunta: texto,
        resposta: limparTextoIa(resposta.resposta),
        fontes: (resposta.fontes ?? []).map((f) => ({
          ...f,
          titulo: limparTextoIa(f.titulo),
          trecho: limparTextoIa(f.trecho),
        })),
      };
      this.historico.update((lista) => [item, ...lista]);
      this.pergunta.set('');
    } catch (err) {
      this.erro.set(safeErrorMessage(err, 'Não foi possível consultar as normas institucionais.'));
    } finally {
      this.consultando.set(false);
    }
  }

  async indexarDocumentos(): Promise<void> {
    this.indexando.set(true);
    this.erroIndexacao.set('');
    this.resultadoIndexacao.set('');

    try {
      const resposta = await this.normasApi.indexarDocumentos();
      this.resultadoIndexacao.set(
        `Base de regulamentos atualizada com sucesso (${resposta.chunksIndexados} trecho(s) processado(s)).`,
      );
    } catch (err) {
      this.erroIndexacao.set(
        safeErrorMessage(err, 'Não foi possível indexar os documentos normativos.'),
      );
    } finally {
      this.indexando.set(false);
    }
  }

  formatarSimilaridade(valor: number): string {
    const normalizado = Math.max(0, Math.min(1, valor));
    return `${Math.round(normalizado * 100)}%`;
  }

  ouvirResposta(texto: string): void {
    if (this.a11y.lendo()) {
      this.a11y.pararLeitura();
      return;
    }
    this.a11y.lerTexto(texto);
  }
}
