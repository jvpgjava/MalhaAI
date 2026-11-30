package br.edu.malhaai.infrastructure.adapter.out.persistence;

import br.edu.malhaai.domain.model.AlunoProgresso;
import br.edu.malhaai.domain.model.Disciplina;
import br.edu.malhaai.domain.model.Email;
import br.edu.malhaai.domain.model.OfertaSemestral;
import br.edu.malhaai.domain.model.Papel;
import br.edu.malhaai.domain.model.PreRequisito;
import br.edu.malhaai.domain.model.Semestre;
import br.edu.malhaai.domain.model.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import({
        DisciplinaRepositoryAdapter.class,
        PreRequisitoRepositoryAdapter.class,
        OfertaSemestralRepositoryAdapter.class,
        ConflitoHorarioRepositoryAdapter.class,
        AlunoProgressoRepositoryAdapter.class,
        UsuarioRepositoryAdapter.class
})
class PersistenceAdaptersTest {

    @Autowired
    private DisciplinaRepositoryAdapter disciplinaAdapter;

    @Autowired
    private PreRequisitoRepositoryAdapter preRequisitoAdapter;

    @Autowired
    private OfertaSemestralRepositoryAdapter ofertaAdapter;

    @Autowired
    private AlunoProgressoRepositoryAdapter progressoAdapter;

    @Autowired
    private UsuarioRepositoryAdapter usuarioAdapter;

    @Test
    void devePersistirDisciplinasPreRequisitosEOfertaComUpsert() {
        Disciplina d1 = disciplinaAdapter.save(Disciplina.nova("Introdução à Computação", 1, 60));
        Disciplina d2 = disciplinaAdapter.save(Disciplina.nova("Programação I", 2, 90));

        PreRequisito pr = preRequisitoAdapter.save(PreRequisito.novo(d2.id(), d1.id()));
        assertThat(pr.id()).isNotNull();
        assertThat(preRequisitoAdapter.existsByDisciplinaIdAndPreRequisitoId(d2.id(), d1.id())).isTrue();

        Semestre semestre = Semestre.de("2026.1");
        OfertaSemestral criada = ofertaAdapter.save(OfertaSemestral.nova(d1.id(), semestre, 50, true));
        OfertaSemestral atualizada = ofertaAdapter.save(OfertaSemestral.nova(d1.id(), Semestre.de("2026/1"), 35, false));

        assertThat(atualizada.id()).isEqualTo(criada.id());
        assertThat(atualizada.vagas()).isEqualTo(35);
        assertThat(atualizada.ofertada()).isFalse();
        assertThat(ofertaAdapter.findDisciplinaIdsOfertadas(Optional.of(semestre))).doesNotContain(d1.id());
    }

    @Test
    void devePersistirUsuarioESubstituirProgressoDoAluno() {
        Disciplina d1 = disciplinaAdapter.save(Disciplina.nova("Cálculo I", 1, 90));
        Disciplina d2 = disciplinaAdapter.save(Disciplina.nova("Cálculo II", 2, 90));
        Usuario usuario = usuarioAdapter.save(Usuario.novo(Email.de("aluno@uni.edu"), "hash-bcrypt", Papel.ALUNO));

        progressoAdapter.save(new AlunoProgresso(usuario.id(), Set.of(d1.id())));
        progressoAdapter.save(new AlunoProgresso(usuario.id(), Set.of(d1.id(), d2.id())));

        Optional<AlunoProgresso> carregado = progressoAdapter.findByUsuarioId(usuario.id());
        assertThat(carregado).isPresent();
        assertThat(carregado.get().disciplinasConcluidas()).containsExactlyInAnyOrder(d1.id(), d2.id());
    }
}
