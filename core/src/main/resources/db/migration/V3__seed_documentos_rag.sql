INSERT INTO documento_institucional (id, titulo, conteudo) VALUES
(
    1,
    'Regimento Acadêmico — Estudo Especial e REA',
    'Art. 42. O Regime de Exercícios Domiciliares Alternativos (REA), também denominado estudo especial, poderá ser concedido ao discente que, faltando uma ou duas disciplinas para a conclusão do curso, não possa cursá-las em regime regular por ausência de oferta no semestre ou por conflito de horário insanável com outra disciplina pendente.

Art. 43. A solicitação de REA deve ser protocolada junto à Coordenação do Curso até o décimo dia útil do período letivo, acompanhada de comprovação do histórico acadêmico e da justificativa. O deferimento cabe à Coordenação, ouvido o colegiado quando necessário. O conteúdo e a forma de avaliação do estudo especial serão definidos pelo docente responsável pela disciplina.'
),
(
    2,
    'Fontes confiáveis — orientação de percurso curricular',
    'Diretrizes internas MalhaAI para orientar alunos: priorizar disciplinas ofertadas no semestre atual cujos pré-requisitos já foram cumpridos; começar pelas de menor semestre sugerido; não pular pré-requisitos; alinhar o trajeto ao caminho crítico restante; consultar a coordenação quando a oferta não cobrir o trajeto.'
),
(
    3,
    'Roadmaps de percurso gerados pelo MalhaAI',
    'Repositório de orientações de percurso geradas a partir da oferta semestral, progresso do aluno e fontes confiáveis. Usado como contexto RAG em consultas posteriores.'
),
(
    4,
    'Buscas web confiáveis — orientação tecnológica',
    'Repositório de trechos obtidos de domínios allowlist usados como contexto RAG nas orientações de percurso por disciplina.'
);

SELECT setval('documento_institucional_id_seq', (SELECT MAX(id) FROM documento_institucional));

INSERT INTO documento_chunk (documento_id, titulo, trecho, embedding, fonte_tipo) VALUES
(
    1,
    'REA — elegibilidade',
    'Art. 42. O Regime de Exercícios Domiciliares Alternativos (REA), também denominado estudo especial, poderá ser concedido ao discente que, faltando uma ou duas disciplinas para a conclusão do curso, não possa cursá-las em regime regular por ausência de oferta no semestre ou por conflito de horário insanável com outra disciplina pendente.',
    NULL,
    'NORMA'
),
(
    1,
    'REA — solicitação',
    'Art. 43. A solicitação de REA deve ser protocolada junto à Coordenação do Curso até o décimo dia útil do período letivo, acompanhada de comprovação do histórico acadêmico e da justificativa. O deferimento cabe à Coordenação, ouvido o colegiado quando necessário. O conteúdo e a forma de avaliação do estudo especial serão definidos pelo docente responsável pela disciplina.',
    NULL,
    'NORMA'
),
(
    2,
    'Prioridade: ofertado + pré-requisitos ok',
    'Regra confiável de montagem de grade: entre as disciplinas ofertadas no semestre, o aluno deve cursar primeiro aquelas cujos pré-requisitos já foram concluídos. Em empate, preferir a de menor semestre sugerido na matriz e, em seguida, as que estão no caminho crítico restante até a formatura.',
    NULL,
    'FONTE_CONFIAVEL'
),
(
    2,
    'Não pular pré-requisitos',
    'Não se deve indicar disciplinas cujo pré-requisito ainda não foi cumprido, mesmo que estejam ofertadas. O roadmap deve respeitar a ordem topológica do grafo curricular.',
    NULL,
    'FONTE_CONFIAVEL'
),
(
    2,
    'Oferta insuficiente',
    'Se nenhuma disciplina do trajeto restante estiver ofertada no semestre consultado, o aluno deve ser alertado a falar com a coordenação ou escolher outro semestre de referência, em vez de inventar ofertas.',
    NULL,
    'FONTE_CONFIAVEL'
);
