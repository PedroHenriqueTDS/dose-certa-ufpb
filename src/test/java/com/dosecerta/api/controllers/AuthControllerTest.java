package com.dosecerta.api.controllers;

import com.dosecerta.api.services.AuthService;
import com.dosecerta.api.services.TooManyLoginAttemptsException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private AuthService authService;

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
}
