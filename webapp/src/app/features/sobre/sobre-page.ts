import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';

import { A11yStore } from '../../core/a11y/a11y.store';
import { AuthStore } from '../../core/auth/auth.store';
import { UiBadgeComponent } from '../../shared/ui/ui-badge/ui-badge';
import { UiCardComponent } from '../../shared/ui/ui-card/ui-card';

interface RecursoPlataforma {
  titulo: string;
  tag: string;
  descricao: string;
}

interface PerfilPublico {
  papel: string;
  beneficio: string;
}

@Component({
  selector: 'app-sobre-page',
  imports: [RouterLink, UiBadgeComponent, UiCardComponent],
  templateUrl: './sobre-page.html',
  styleUrl: './sobre-page.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SobrePage {
  readonly auth = inject(AuthStore);
  readonly a11y = inject(A11yStore);

  readonly recursos: readonly RecursoPlataforma[] = [
    {
      titulo: 'Grafo Curricular Interativo',
      tag: 'Visão completa',
      descricao:
        'Transforma a matriz do curso em um mapa visual organizado por semestre, destacando pré-requisitos, matérias ofertadas e disciplinas concluídas.',
    },
    {
      titulo: 'Orientação de Percurso com IA',
      tag: 'Planejamento inteligente',
      descricao:
        'Sugere por qual disciplina começar e a ordem ideal de matrícula no semestre, tanto para iniciantes quanto para quem tem uma matéria prioritária.',
    },
    {
      titulo: 'Simulação de Reprovação',
      tag: 'Prevenção de atrasos',
      descricao:
        'Permite simular o impacto de uma eventual reprovação em qualquer matéria e visualizar na hora se a formatura seria adiada.',
    },
    {
      titulo: 'Menor Caminho até Eletivas',
      tag: 'Foco em objetivos',
      descricao:
        'Calcula a sequência mínima de pré-requisitos necessários para destravar uma eletiva ou disciplina avançada de interesse.',
    },
    {
      titulo: 'Elegibilidade Automática ao REA',
      tag: 'Estudo especial',
      descricao:
        'Identifica automaticamente quais disciplinas pendentes podem ser solicitadas em Regime de Estudos Alternativos por falta de oferta ou conflito de horário.',
    },
    {
      titulo: 'Normas Acadêmicas e Acessibilidade',
      tag: 'Inclusão universal',
      descricao:
        'Responde dúvidas em linguagem natural citando os regulamentos oficiais e conta com VLibras, leitor de voz, alto contraste, modo daltônico e leitura para dislexia.',
    },
  ];

  readonly perfis: readonly PerfilPublico[] = [
    {
      papel: 'Estudantes',
      beneficio:
        'Planejam a matrícula de cada semestre com clareza, acompanham a carga horária cumprida, evitam gargalos na grade e tiram dúvidas sobre normas.',
    },
    {
      papel: 'Professores e Orientadores',
      beneficio:
        'Apoiam a orientação acadêmica visualizando dependências do currículo, explicações de impacto no curso e mantendo a base de regulamentos atualizada.',
    },
    {
      papel: 'Coordenação de Curso',
      beneficio:
        'Gerenciam ofertas semestrais, vagas, novas disciplinas e pré-requisitos com validação automática contra ciclos na matriz curricular.',
    },
  ];

  ouvirApresentacao(): void {
    if (this.a11y.lendo()) {
      this.a11y.pararLeitura();
      return;
    }
    this.a11y.lerConteudoPrincipal();
  }
}
