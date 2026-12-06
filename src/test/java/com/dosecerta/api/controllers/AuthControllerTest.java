package com.dosecerta.api.controllers;

import com.dosecerta.api.security.TokenProvider;
import com.dosecerta.api.services.AuthService;
import com.dosecerta.api.services.TooManyLoginAttemptsException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private AuthService authService;
    @MockBean private TokenProvider tokenProvider;

    @Test
    void login_pinIncorreto_deveRetornar401ComErroGenerico() throws Exception {
        when(authService.autenticarComPin(eq(1L), eq("9999"), anyString()))
                .thenThrow(new IllegalArgumentException("Credenciais invalidas"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(1L, "9999"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("Credenciais invalidas"));
    }

    @Test
    void login_muitasTentativas_deveRetornar429() throws Exception {
        when(authService.autenticarComPin(eq(1L), eq("1234"), anyString()))
                .thenThrow(new TooManyLoginAttemptsException());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(1L, "1234"))))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void register_semConsentimento_deveRetornar400() throws Exception {
        doThrow(new IllegalArgumentException("E necessario concordar com o aviso de privacidade e uso de dados"))
                .when(authService).cadastrarUsuario(10L, "1234", false);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":10,\"pin\":\"1234\",\"consentimento\":false}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void register_comConsentimento_deveRetornar201() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":10,\"pin\":\"1234\",\"consentimento\":true}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(10));

        verify(authService).cadastrarUsuario(10L, "1234", true);
    }

    @Test
    void alterarPin_semToken_deveRetornar401() throws Exception {
        mockMvc.perform(patch("/api/v1/auth/pin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pinAtual\":\"1234\",\"novoPin\":\"4321\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void alterarPin_autenticado_deveRetornar200() throws Exception {
        when(tokenProvider.obterUsuarioId("tok")).thenReturn(Optional.of(10L));

        mockMvc.perform(patch("/api/v1/auth/pin")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer tok")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pinAtual\":\"1234\",\"novoPin\":\"4321\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("PIN alterado com sucesso"));

        verify(authService).alterarPin(10L, "1234", "4321");
    }

    @Test
    void excluirConta_autenticado_deveRetornar200() throws Exception {
        when(tokenProvider.obterUsuarioId("tok")).thenReturn(Optional.of(10L));

        mockMvc.perform(delete("/api/v1/auth/account")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer tok")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pin\":\"1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Conta e dados excluidos permanentemente"));

        verify(authService).excluirConta(10L, "1234");
    }
}
