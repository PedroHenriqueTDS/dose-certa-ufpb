package com.dosecerta.api.controllers;

import com.dosecerta.api.models.ReceitaEntity;
import com.dosecerta.api.services.ReceitaNaoEncontradaException;
import com.dosecerta.api.services.ReceitaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReceitaController.class)
class ReceitaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ReceitaService receitaService;

    @Test
    void fixar_requisicaoValida_deveRetornar201ComReceita() throws Exception {
        FixarReceitaRequest request = new FixarReceitaRequest(1L, "uploads/receita.jpg");
        ReceitaEntity receita = criarReceita(15L, 1L, "uploads/receita.jpg");
        when(receitaService.fixarReceita(1L, "uploads/receita.jpg")).thenReturn(receita);

        mockMvc.perform(post("/api/v1/receitas/fixar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(15))
                .andExpect(jsonPath("$.pacienteId").value(1))
                .andExpect(jsonPath("$.urlImagem").value("uploads/receita.jpg"))
                .andExpect(jsonPath("$.fixada").value(true));

        verify(receitaService).fixarReceita(1L, "uploads/receita.jpg");
    }

    @Test
    void fixar_formatoInvalido_deveRetornar400() throws Exception {
        FixarReceitaRequest request = new FixarReceitaRequest(1L, "uploads/receita.pdf");
        when(receitaService.fixarReceita(1L, "uploads/receita.pdf"))
                .thenThrow(new IllegalArgumentException("Formato de imagem invalido"));

        mockMvc.perform(post("/api/v1/receitas/fixar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Formato de imagem invalido"));
    }

    @Test
    void obterFixada_comReceitaAtiva_deveRetornar200() throws Exception {
        ReceitaEntity receita = criarReceita(15L, 1L, "uploads/receita.png");
        when(receitaService.obterReceitaFixada(1L)).thenReturn(receita);

        mockMvc.perform(get("/api/v1/receitas/paciente/1/fixada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(15))
                .andExpect(jsonPath("$.pacienteId").value(1))
                .andExpect(jsonPath("$.fixada").value(true));
    }

    @Test
    void obterFixada_semReceitaAtiva_deveRetornar404() throws Exception {
        when(receitaService.obterReceitaFixada(1L))
                .thenThrow(new ReceitaNaoEncontradaException(
                        "Nenhuma receita fixada encontrada para o paciente"));

        mockMvc.perform(get("/api/v1/receitas/paciente/1/fixada"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value(
                        "Nenhuma receita fixada encontrada para o paciente"));
    }

    private ReceitaEntity criarReceita(Long id, Long pacienteId, String urlImagem) {
        ReceitaEntity receita = new ReceitaEntity();
        receita.setId(id);
        receita.setPacienteId(pacienteId);
        receita.setUrlImagem(urlImagem);
        receita.setFixada(true);
        return receita;
    }
}
