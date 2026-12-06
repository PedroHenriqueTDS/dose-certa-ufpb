package com.dosecerta.api.controllers;

import com.dosecerta.api.models.ReceitaEntity;
import com.dosecerta.api.models.UsuarioEntity;
import com.dosecerta.api.repositories.ReceitaRepository;
import com.dosecerta.api.repositories.UsuarioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@Transactional
class ReceitaUploadIntegrationTest {

    private static final long PACIENTE_ID = 9001L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ReceitaRepository receitaRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void criarPaciente() {
        UsuarioEntity paciente = new UsuarioEntity();
        paciente.setId(PACIENTE_ID);
        paciente.setPin("1234");
        usuarioRepository.saveAndFlush(paciente);
    }

    @Test
    void pacienteDeveEnviarEConsultarFotoDaReceitaComAcessoProtegido() throws Exception {
        String token = autenticarPaciente();
        byte[] foto = criarImagemPng();
        MockMultipartFile arquivo = new MockMultipartFile(
                "foto", "receita.png", MediaType.IMAGE_PNG_VALUE, foto);

        mockMvc.perform(multipart("/api/v1/receitas/fixar")
                        .file(arquivo)
                        .param("pacienteId", Long.toString(PACIENTE_ID))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipoImagem").value(MediaType.IMAGE_PNG_VALUE))
                .andExpect(jsonPath("$.imagem").doesNotExist());

        ReceitaEntity receita = receitaRepository.findByPacienteIdAndFixadaTrue(PACIENTE_ID)
                .orElseThrow();
        assertArrayEquals(foto, receita.getImagem());

        byte[] bytesBrutosNoBanco = jdbcTemplate.queryForObject(
                "SELECT imagem FROM receitas WHERE id = ?",
                byte[].class,
                receita.getId());
        assertFalse(Arrays.equals(foto, bytesBrutosNoBanco),
                "A imagem armazenada no banco deve estar criptografada em repouso");

        mockMvc.perform(get("/api/v1/receitas/paciente/{pacienteId}/fixada/imagem", PACIENTE_ID)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(content().bytes(foto));

        mockMvc.perform(get("/api/v1/receitas/paciente/{pacienteId}/fixada/imagem", PACIENTE_ID))
                .andExpect(status().isUnauthorized());
    }

    private String autenticarPaciente() throws Exception {
        String resposta = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "userId", PACIENTE_ID,
                                "pin", "1234"
                        ))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(resposta).get("token").asText();
    }

    private byte[] criarImagemPng() throws Exception {
        BufferedImage imagem = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ImageIO.write(imagem, "png", output);
        return output.toByteArray();
    }
}
