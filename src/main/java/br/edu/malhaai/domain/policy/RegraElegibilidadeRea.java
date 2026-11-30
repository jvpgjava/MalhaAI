package br.edu.malhaai.domain.policy;

import br.edu.malhaai.domain.model.ConflitoHorario;
import br.edu.malhaai.domain.model.ElegibilidadeRea;
import br.edu.malhaai.domain.model.MotivoRea;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class RegraElegibilidadeRea {

    public static final int MIN_PENDENTES_REA = 1;
    public static final int MAX_PENDENTES_REA = 2;

    public List<ElegibilidadeRea> avaliar(
            Set<Long> todasDisciplinasIds,
            Set<Long> concluidasIds,
            Set<Long> ofertadasIds,
            List<ConflitoHorario> conflitos
    ) {
        if (todasDisciplinasIds == null || todasDisciplinasIds.isEmpty()) {
            return List.of();
        }
        Set<Long> feitas = concluidasIds == null ? Set.of() : concluidasIds;
        Set<Long> ofertadas = ofertadasIds == null ? Set.of() : ofertadasIds;
        List<ConflitoHorario> listaConflitos = conflitos == null ? List.of() : conflitos;

        Set<Long> pendentes = new LinkedHashSet<>(todasDisciplinasIds);
        pendentes.removeAll(feitas);

        if (pendentes.size() < MIN_PENDENTES_REA || pendentes.size() > MAX_PENDENTES_REA) {
            return List.of();
        }

        List<ElegibilidadeRea> elegiveis = new ArrayList<>();
        List<Long> pendentesOrdenados = pendentes.stream().sorted(Comparator.naturalOrder()).toList();
        for (Long pendenteId : pendentesOrdenados) {
            if (!ofertadas.contains(pendenteId)) {
                elegiveis.add(new ElegibilidadeRea(pendenteId, MotivoRea.NAO_OFERTADA));
                continue;
            }
            if (temConflitoComOutraPendencia(pendenteId, pendentes, listaConflitos)) {
                elegiveis.add(new ElegibilidadeRea(pendenteId, MotivoRea.CONFLITO_HORARIO));
            }
        }
        return List.copyOf(elegiveis);
    }

    private boolean temConflitoComOutraPendencia(
            Long disciplinaId,
            Set<Long> pendentes,
            List<ConflitoHorario> conflitos
    ) {
        for (ConflitoHorario conflito : conflitos) {
            if (conflito.envolveDisciplinaComOutro(disciplinaId, pendentes)) {
                return true;
            }
        }
        return false;
    }
}
