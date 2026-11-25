package com.dosecerta.api.services;

import com.dosecerta.api.models.ReceitaEntity;
import com.dosecerta.api.repositories.ReceitaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReceitaServiceTest {

    @Mock
    private ReceitaRepository receitaRepository;

    @InjectMocks
    private ReceitaService receitaService;

    // CA01: Fixar nova receita deve desativar a anterior e ativar a nova, chamando save 2x
    @Test
    void fixarReceita_comReceitaAntigaFixada_deveDesfixarAntigaEFixarNova() {
        // GIVEN (Dado) - paciente 1L com receita antiga (id=10L) ainda fixada
        Long pacienteId = 1L;
        String novaUrl = "uploads/receita_novembro.jpg";

        ReceitaEntity receitaAntiga = new ReceitaEntity();
        receitaAntiga.setId(10L);
        receitaAntiga.setFixada(true);

        when(receitaRepository.findByPacienteIdAndFixadaTrue(pacienteId))
                .thenReturn(Optional.of(receitaAntiga));
        when(receitaRepository.save(any(ReceitaEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // WHEN (Quando) - chamar fixarReceita com a nova URL de imagem
        ReceitaEntity novaReceita = receitaService.fixarReceita(pacienteId, novaUrl);

        // THEN (Entao) - save chamado 2x: 1a com a antiga (fixada=false), 2a com a nova (fixada=true)
        ArgumentCaptor<ReceitaEntity> captor = ArgumentCaptor.forClass(ReceitaEntity.class);
        verify(receitaRepository, times(2)).save(captor.capture());

        List<ReceitaEntity> salvas = captor.getAllValues();
        assertFalse(salvas.get(0).isFixada(), "A receita antiga deve ter fixada = false apos desvincular");
        assertTrue(salvas.get(1).isFixada(), "A nova receita deve ter fixada = true");
        assertEquals(novaUrl, salvas.get(1).getUrlImagem());
        assertTrue(novaReceita.isFixada());
        assertEquals(novaUrl, novaReceita.getUrlImagem());
    }

    // CA02: obterReceitaFixada deve retornar a receita ativa do paciente
    @Test
    void obterReceitaFixada_comReceitaAtiva_deveRetornarReceitaFixada() {
        // GIVEN (Dado) - paciente 1L possui uma receita fixada com URL "uploads/receita.png"
        Long pacienteId = 1L;
        ReceitaEntity receitaFixada = new ReceitaEntity();
        receitaFixada.setFixada(true);
        receitaFixada.setUrlImagem("uploads/receita.png");

        when(receitaRepository.findByPacienteIdAndFixadaTrue(pacienteId))
                .thenReturn(Optional.of(receitaFixada));

        // WHEN (Quando) - chamar obterReceitaFixada para o paciente
        ReceitaEntity resultado = receitaService.obterReceitaFixada(pacienteId);

        // THEN (Entao) - deve retornar a receita com fixada=true e a URL correta
        assertTrue(resultado.isFixada());
        assertEquals("uploads/receita.png", resultado.getUrlImagem());
    }

    // CA03: extensao de arquivo invalida deve lancar excecao sem interagir com o repositorio
    @Test
    void fixarReceita_extensaoInvalida_deveLancarExcecaoSemInteragirComRepositorio() {
        // GIVEN (Dado) - URL apontando para arquivo .txt (formato nao permitido)
        Long pacienteId = 1L;
        String urlInvalida = "uploads/receita.txt";

        // WHEN (Quando) / THEN (Entao) - deve lancar excecao com mensagem de formato invalido
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> receitaService.fixarReceita(pacienteId, urlInvalida)
        );
        assertEquals("Formato de imagem invalido. Use JPG ou PNG", ex.getMessage());
        verifyNoInteractions(receitaRepository);
    }
}
