package com.dosecerta.api.controllers;

import com.dosecerta.api.models.ReceitaEntity;
import com.dosecerta.api.security.TokenProvider;
import com.dosecerta.api.services.ReceitaNaoEncontradaException;
import com.dosecerta.api.services.ReceitaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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

    @MockBean
    private TokenProvider tokenProvider;

    @Test
    void fixar_requisicaoValida_deveRetornar201ComReceita() throws Exception {
        FixarReceitaRequest request = new FixarReceitaRequest(1L, "uploads/receita.jpg");
        ReceitaEntity receita = criarReceita(15L, 1L, "uploads/receita.jpg");
        when(tokenProvider.obterUsuarioId("token-valido")).thenReturn(Optional.of(1L));
        when(receitaService.fixarReceita(1L, "uploads/receita.jpg")).thenReturn(receita);

        mockMvc.perform(post("/api/v1/receitas/fixar")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-valido")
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
        when(tokenProvider.obterUsuarioId("token-valido")).thenReturn(Optional.of(1L));
        when(receitaService.fixarReceita(1L, "uploads/receita.pdf"))
                .thenThrow(new IllegalArgumentException("Formato de imagem invalido"));

        mockMvc.perform(post("/api/v1/receitas/fixar")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-valido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Formato de imagem invalido"));
    }

    @Test
    void fixarFoto_requisicaoValida_deveSalvarFotoEExigirSessaoDoPaciente() throws Exception {
        byte[] foto = {1, 2, 3};
        MockMultipartFile arquivo = new MockMultipartFile(
                "foto", "receita.png", "image/png", foto);
        ReceitaEntity receita = criarReceita(15L, 1L, null);
        when(tokenProvider.obterUsuarioId("token-valido")).thenReturn(Optional.of(1L));
        when(receitaService.fixarReceita(eq(1L), any(byte[].class))).thenReturn(receita);

        mockMvc.perform(multipart("/api/v1/receitas/fixar")
                        .file(arquivo)
                        .param("pacienteId", "1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-valido"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(15))
                .andExpect(jsonPath("$.urlImagem").doesNotExist());

        ArgumentCaptor<byte[]> imagemCaptor = ArgumentCaptor.forClass(byte[].class);
        verify(receitaService).fixarReceita(eq(1L), imagemCaptor.capture());
        assertArrayEquals(foto, imagemCaptor.getValue());
    }

    @Test
    void fixarFoto_semToken_deveRetornar401() throws Exception {
        mockMvc.perform(multipart("/api/v1/receitas/fixar")
                        .file(new MockMultipartFile("foto", "receita.png", "image/png", new byte[]{1}))
                        .param("pacienteId", "1"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("Token de acesso invalido ou expirado"));
    }

    @Test
    void fixarFoto_tokenDeOutroPaciente_deveRetornar403() throws Exception {
        when(tokenProvider.obterUsuarioId("token-valido")).thenReturn(Optional.of(2L));

        mockMvc.perform(multipart("/api/v1/receitas/fixar")
                        .file(new MockMultipartFile("foto", "receita.png", "image/png", new byte[]{1}))
                        .param("pacienteId", "1")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-valido"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").value("Acesso negado para este paciente"));
    }

    @Test
    void obterFixada_comReceitaAtiva_deveRetornar200() throws Exception {
        ReceitaEntity receita = criarReceita(15L, 1L, "uploads/receita.png");
        when(tokenProvider.obterUsuarioId("token-valido")).thenReturn(Optional.of(1L));
        when(receitaService.obterReceitaFixada(1L)).thenReturn(receita);

        mockMvc.perform(get("/api/v1/receitas/paciente/1/fixada")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-valido"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(15))
                .andExpect(jsonPath("$.pacienteId").value(1))
                .andExpect(jsonPath("$.fixada").value(true));
    }

    @Test
    void obterFixada_semReceitaAtiva_deveRetornar404() throws Exception {
        when(tokenProvider.obterUsuarioId("token-valido")).thenReturn(Optional.of(1L));
        when(receitaService.obterReceitaFixada(1L))
                .thenThrow(new ReceitaNaoEncontradaException(
                        "Nenhuma receita fixada encontrada para o paciente"));

        mockMvc.perform(get("/api/v1/receitas/paciente/1/fixada")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-valido"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value(
                        "Nenhuma receita fixada encontrada para o paciente"));
    }

    @Test
    void obterImagemFixada_receitaComFoto_deveRetornarImagemSemCache() throws Exception {
        byte[] foto = {1, 2, 3};
        ReceitaEntity receita = criarReceita(15L, 1L, null);
        receita.setImagem(foto);
        receita.setTipoImagem("image/png");
        when(tokenProvider.obterUsuarioId("token-valido")).thenReturn(Optional.of(1L));
        when(receitaService.obterReceitaFixada(1L)).thenReturn(receita);

        mockMvc.perform(get("/api/v1/receitas/paciente/1/fixada/imagem")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer token-valido"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(content().bytes(foto))
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL,
                        org.hamcrest.Matchers.containsString("no-store")));
    }

    @Test
    void obterFixada_semToken_deveRetornar401() throws Exception {
        mockMvc.perform(get("/api/v1/receitas/paciente/1/fixada"))
                .andExpect(status().isUnauthorized());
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
