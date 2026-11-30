package br.edu.malhaai.application.port.in;

import br.edu.malhaai.domain.model.ModoOrientacao;
import br.edu.malhaai.domain.model.OrientacaoEstruturada;
import br.edu.malhaai.domain.model.Semestre;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrientarPercursoUseCase {

    record OrientacaoPercursoResultado(
            String semestre,
            ModoOrientacao modo,
            Long destinoId,
            List<Long> caminhoIds,
            List<String> caminhoNomes,
            List<Long> proximasOfertadasIds,
            List<String> proximasOfertadasNomes,
            Long primeiraDisciplinaId,
            String primeiraDisciplinaNome,
            OrientacaoEstruturada orientacao,
            boolean iaDisponivel,
            boolean roadmapIndexado
    ) {
    }

    OrientacaoPercursoResultado executar(UUID usuarioId, Semestre semestre, Optional<Long> destinoPrioridadeId);
}
