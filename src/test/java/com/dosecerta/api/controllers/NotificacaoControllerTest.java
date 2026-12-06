package com.dosecerta.api.controllers;

import com.dosecerta.api.models.NotificacaoEntity;
import com.dosecerta.api.repositories.NotificacaoRepository;
import com.dosecerta.api.security.TokenProvider;
import com.dosecerta.api.services.NotificacaoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificacaoController.class)
@Import(NotificacaoService.class)
class NotificacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NotificacaoRepository notificacaoRepository;

    @MockBean
    private TokenProvider tokenProvider;

    @BeforeEach
    void autenticarPacienteDeTeste() {
        when(tokenProvider.obterUsuarioId("token-valido")).thenReturn(Optional.of(1L));
    }

    @Test
    void agendar_requisicaoValidaComPrivacidade_deveRetornar201EMensagemGenerica() throws Exception {
        LocalDateTime horario = LocalDateTime.now().plusHours(2);
        AgendarNotificacaoRequest request = new AgendarNotificacaoRequest(
                1L, "Losartana 50mg", horario, true
        );

        when(notificacaoRepository.save(any(NotificacaoEntity.class)))
                .thenAnswer(invocation -> {
                    NotificacaoEntity entity = invocation.getArgument(0);
                    entity.setId(10L);
                    return entity;
                });

        mockMvc.perform(post("/api/v1/notificacoes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-valido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.pacienteId").value(1))
                .andExpect(jsonPath("$.ocultarNome").value(true))
                .andExpect(jsonPath("$.mensagemTelaBloqueio").value("Hora da sua medicacao - DoseCerta"));
    }

    @Test
    void agendar_requisicaoValidaSemPrivacidade_deveRetornar201EMensagemComMedicamento() throws Exception {
        LocalDateTime horario = LocalDateTime.now().plusHours(2);
        AgendarNotificacaoRequest request = new AgendarNotificacaoRequest(
                1L, "Losartana 50mg", horario, false
        );

        when(notificacaoRepository.save(any(NotificacaoEntity.class)))
                .thenAnswer(invocation -> {
                    NotificacaoEntity entity = invocation.getArgument(0);
                    entity.setId(11L);
                    return entity;
                });

        mockMvc.perform(post("/api/v1/notificacoes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-valido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.ocultarNome").value(false))
                .andExpect(jsonPath("$.mensagemTelaBloqueio").value("Hora de tomar: Losartana 50mg"));
    }

    @Test
    void agendar_horarioInvalido_deveRetornar400ComMensagemErro() throws Exception {
        LocalDateTime horarioPassado = LocalDateTime.now().minusHours(1);
        AgendarNotificacaoRequest request = new AgendarNotificacaoRequest(
                1L, "Losartana 50mg", horarioPassado, false
        );

        mockMvc.perform(post("/api/v1/notificacoes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-valido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Horario de lembrete invalido"));

        verify(notificacaoRepository, never()).save(any());
    }

    @Test
    void agendar_nomeMedicamentoVazioSemPrivacidade_deveRetornar400ComMensagemErro() throws Exception {
        LocalDateTime horarioFuturo = LocalDateTime.now().plusHours(1);
        AgendarNotificacaoRequest request = new AgendarNotificacaoRequest(
                1L, "   ", horarioFuturo, false
        );

        mockMvc.perform(post("/api/v1/notificacoes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-valido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Nome do medicamento obrigatorio"));

        verify(notificacaoRepository, never()).save(any());
    }

    @Test
    void agendar_semToken_deveRetornar401() throws Exception {
        AgendarNotificacaoRequest request = new AgendarNotificacaoRequest(
                1L, "Medicamento", LocalDateTime.now().plusHours(1), true
        );

        mockMvc.perform(post("/api/v1/notificacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
        verify(notificacaoRepository, never()).save(any());
    }

    @Test
    void agendar_comTokenDeOutroPaciente_deveRetornar403() throws Exception {
        AgendarNotificacaoRequest request = new AgendarNotificacaoRequest(
                2L, "Medicamento", LocalDateTime.now().plusHours(1), true
        );

        mockMvc.perform(post("/api/v1/notificacoes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-valido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
        verify(notificacaoRepository, never()).save(any());
    }

    @Test
    void listar_semToken_deveRetornar401() throws Exception {
        mockMvc.perform(get("/api/v1/notificacoes")).andExpect(status().isUnauthorized());
    }

    @Test
    void listar_comToken_deveConsultarSomentePacienteAutenticado() throws Exception {
        when(notificacaoRepository.findByPacienteIdOrderByHorarioAgendadoAsc(1L)).thenReturn(List.of());
        mockMvc.perform(get("/api/v1/notificacoes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-valido"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        verify(notificacaoRepository).findByPacienteIdOrderByHorarioAgendadoAsc(1L);
    }

    @Test
    void remover_semToken_deveRetornar401() throws Exception {
        mockMvc.perform(delete("/api/v1/notificacoes/8")).andExpect(status().isUnauthorized());
    }
}
