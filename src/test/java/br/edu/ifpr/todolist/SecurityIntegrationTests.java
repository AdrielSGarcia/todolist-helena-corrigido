package br.edu.ifpr.todolist;

import br.edu.ifpr.todolist.model.Tarefa;
import br.edu.ifpr.todolist.repository.TarefaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TarefaRepository tarefaRepository;

    private Long tarefaExistenteId;

    @BeforeEach
    void setUp() {
        tarefaRepository.deleteAll();
        Tarefa tarefa = new Tarefa();
        tarefa.setTitulo("Estudar Spring Security");
        tarefa.setDescricao("Corrigir rotas e seguranca");
        tarefa.setPrazo(LocalDate.of(2026, 12, 10));
        tarefa.setStatus("PENDENTE");
        tarefaExistenteId = tarefaRepository.save(tarefa).getId();
    }

    @Test
    void semCredenciaisDeveRetornar401() throws Exception {
        mockMvc.perform(get("/tarefas/listar"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/tarefas/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Nova tarefa\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void senhaIncorretaDeveRetornar401() throws Exception {
        mockMvc.perform(get("/tarefas/listar")
                        .with(httpBasic("Ursula", "senha_errada")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void usuarioUserPodeListarBuscarECadastrarMasNaoExcluir() throws Exception {
        mockMvc.perform(get("/tarefas/listar")
                        .with(httpBasic("Ursula", "usr1234")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Estudar Spring Security"));

        mockMvc.perform(get("/tarefas/buscarPorId/{id}", tarefaExistenteId)
                        .with(httpBasic("Ursula", "usr1234")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(tarefaExistenteId));

        mockMvc.perform(post("/tarefas/cadastrar")
                        .with(httpBasic("Ursula", "usr1234"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"Tarefa da Ursula\",\"descricao\":\"Teste\",\"prazo\":\"2026-12-15\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Tarefa da Ursula"))
                .andExpect(jsonPath("$.status").value("PENDENTE"));

        mockMvc.perform(delete("/tarefas/excluir/{id}", tarefaExistenteId)
                        .with(httpBasic("Ursula", "usr1234")))
                .andExpect(status().isForbidden());
    }

    @Test
    void usuarioAdminPodeExcluirTarefa() throws Exception {
        mockMvc.perform(delete("/tarefas/excluir/{id}", tarefaExistenteId)
                        .with(httpBasic("Ademir", "adm1234")))
                .andExpect(status().isNoContent());
    }
}
