package br.edu.malhaai.infrastructure.adapter.in.web;

import br.edu.malhaai.application.port.out.PasswordHasherPort;
import br.edu.malhaai.application.port.out.TokenProviderPort;
import br.edu.malhaai.application.port.out.UsuarioRepositoryPort;
import br.edu.malhaai.domain.model.Email;
import br.edu.malhaai.domain.model.Papel;
import br.edu.malhaai.domain.model.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepositoryPort usuarioRepository;

    @Autowired
    private PasswordHasherPort passwordHasher;

    @Autowired
    private TokenProviderPort tokenProvider;

    @Test
    void deveExigirAutenticacaoEmRotasProtegidas() throws Exception {
        mockMvc.perform(get("/api/grafo"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Não autenticado"));
    }

    @Test
    void deveBloquearCadastroPublicoDeCoordenacaoEAceitarAluno() throws Exception {
        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"coord-tentativa@uni.edu","senha":"password123","papel":"COORDENACAO"}
                                """))
                .andExpect(status().isForbidden());

        MvcResult cadastro = mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"aluno1@uni.edu","senha":"password123","papel":"ALUNO"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.papel").value("ALUNO"))
                .andReturn();

        JsonNode body = objectMapper.readTree(cadastro.getResponse().getContentAsString());
        String token = body.get("token").asString();

        mockMvc.perform(get("/api/grafo")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disciplinas").isArray());
    }

    @Test
    void deveImpedirAlunoDeAcessarReaDeOutroUsuarioEOferta() throws Exception {
        Usuario aluno = usuarioRepository.save(Usuario.novo(
                Email.de("aluno-rea@uni.edu"),
                passwordHasher.encode("segredo123"),
                Papel.ALUNO
        ));
        Usuario coord = usuarioRepository.save(Usuario.novo(
                Email.de("coord-rea@uni.edu"),
                passwordHasher.encode("segredo123"),
                Papel.COORDENACAO
        ));

        String tokenAluno = tokenProvider.gerarToken(aluno);
        String tokenCoord = tokenProvider.gerarToken(coord);
        UUID outroAlunoId = UUID.randomUUID();

        mockMvc.perform(get("/api/aluno/{id}/rea", outroAlunoId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAluno))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/oferta")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenAluno)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"disciplinaId":1,"semestre":"2026.1","vagas":40,"ofertada":true}
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/aluno/{id}/rea", aluno.id())
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenCoord))
                .andExpect(status().isOk());
    }

    @Test
    void deveCriarMatrizRejeitarCicloECalcularCaminhoCritico() throws Exception {
        Usuario coord = usuarioRepository.save(Usuario.novo(
                Email.de("coord-matriz@uni.edu"),
                passwordHasher.encode("segredo123"),
                Papel.COORDENACAO
        ));
        String tokenCoord = tokenProvider.gerarToken(coord);

        MvcResult r1 = mockMvc.perform(post("/api/disciplinas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenCoord)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Algoritmos I","semestreSugerido":1,"cargaHoraria":60}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long d1 = objectMapper.readTree(r1.getResponse().getContentAsString()).get("id").asLong();

        MvcResult r2 = mockMvc.perform(post("/api/disciplinas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenCoord)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Algoritmos II","semestreSugerido":2,"cargaHoraria":60}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long d2 = objectMapper.readTree(r2.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/pre-requisitos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenCoord)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"disciplinaId":%d,"preRequisitoId":%d}
                                """.formatted(d2, d1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/pre-requisitos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenCoord)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"disciplinaId":%d,"preRequisitoId":%d}
                                """.formatted(d1, d2)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());

        mockMvc.perform(put("/api/aluno/progresso")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenCoord)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"disciplinasConcluidas":[%d]}
                                """.formatted(d1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disciplinasConcluidas[0]").value(d1));

        mockMvc.perform(get("/api/grafo/caminho-critico")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenCoord))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSemestres").value(1));
    }
}
