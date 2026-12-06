package com.dosecerta.api.controllers;

import com.dosecerta.api.security.TokenProvider;
import com.dosecerta.api.services.DoseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DoseController.class)
class DoseControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private DoseService doseService;
    @MockBean private TokenProvider tokenProvider;

    @BeforeEach
    void configurarToken() {
        when(tokenProvider.obterUsuarioId("token-paciente-1")).thenReturn(Optional.of(1L));
    }

    @Test
    void concluir_semToken_deveRetornar401() throws Exception {
        mockMvc.perform(patch("/api/v1/doses/12/concluir"))
                .andExpect(status().isUnauthorized());
        verifyNoInteractions(doseService);
    }

    @Test
    void adiar_comTokenDeOutroPaciente_deveRetornar403() throws Exception {
        doThrow(new SecurityException("Acesso negado para esta dose"))
                .when(doseService).adiarDose(12L, 1L);

        mockMvc.perform(patch("/api/v1/doses/12/adiar")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-paciente-1"))
                .andExpect(status().isForbidden());
        verify(doseService).adiarDose(12L, 1L);
    }

    @Test
    void concluir_comTokenDoProprioPaciente_deveRetornar200() throws Exception {
        mockMvc.perform(patch("/api/v1/doses/12/concluir")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-paciente-1"))
                .andExpect(status().isOk());
        verify(doseService).registrarDoseTomada(12L, 1L);
    }

    @Test
    void listar_semToken_deveRetornar401() throws Exception {
        mockMvc.perform(get("/api/v1/doses")).andExpect(status().isUnauthorized());
    }

    @Test
    void cadastrar_comToken_deveAssociarPacienteDoToken() throws Exception {
        mockMvc.perform(post("/api/v1/doses")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-paciente-1")
                        .contentType("application/json")
                        .content("{\"medicamento\":\"A\",\"horarioProgramado\":\"2030-01-01T08:00:00\"}"))
                .andExpect(status().isOk());
        verify(doseService).cadastrarDose(eq(1L), eq("A"), any());
    }
}
