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

    @Test
    void fixarReceita_comReceitaAntigaFixada_deveDesfixarAntigaEFixarNova() {
        Long pacienteId = 1L;
        String novaUrl = "uploads/receita_novembro.jpg";
        ReceitaEntity receitaAntiga = new ReceitaEntity();
        receitaAntiga.setId(10L);
        receitaAntiga.setFixada(true);

        when(receitaRepository.findByPacienteIdAndFixadaTrue(pacienteId))
                .thenReturn(Optional.of(receitaAntiga));
        when(receitaRepository.save(any(ReceitaEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReceitaEntity novaReceita = receitaService.fixarReceita(pacienteId, novaUrl);

        ArgumentCaptor<ReceitaEntity> captor = ArgumentCaptor.forClass(ReceitaEntity.class);
        verify(receitaRepository, times(2)).save(captor.capture());
        List<ReceitaEntity> salvas = captor.getAllValues();

        assertFalse(salvas.get(0).isFixada(), "A receita anterior deve ser desfixada primeiro");
        assertTrue(salvas.get(1).isFixada(), "A receita nova deve ficar ativa");
        assertEquals(novaUrl, salvas.get(1).getUrlImagem());
        assertEquals(pacienteId, salvas.get(1).getPacienteId());
        assertNotNull(salvas.get(1).getDataUpload());
        assertTrue(novaReceita.isFixada());
        assertEquals(novaUrl, novaReceita.getUrlImagem());
    }

    @Test
    void fixarReceita_semReceitaAnterior_deveSalvarSomenteNovaReceitaFixada() {
        Long pacienteId = 1L;
        when(receitaRepository.findByPacienteIdAndFixadaTrue(pacienteId)).thenReturn(Optional.empty());
        when(receitaRepository.save(any(ReceitaEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReceitaEntity resultado = receitaService.fixarReceita(pacienteId, "uploads/receita.png");

        verify(receitaRepository, times(1)).save(any(ReceitaEntity.class));
        assertEquals(pacienteId, resultado.getPacienteId());
        assertEquals("uploads/receita.png", resultado.getUrlImagem());
        assertTrue(resultado.isFixada());
    }

    @Test
    void fixarReceita_comExtensaoJpegMaiusculaEParametros_deveAceitarFormato() {
        Long pacienteId = 1L;
        String url = "https://exemplo.test/receitas/documento.JPEG?token=abc#pagina";
        when(receitaRepository.findByPacienteIdAndFixadaTrue(pacienteId)).thenReturn(Optional.empty());
        when(receitaRepository.save(any(ReceitaEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReceitaEntity resultado = receitaService.fixarReceita(pacienteId, url);

        assertEquals(url, resultado.getUrlImagem());
        assertTrue(resultado.isFixada());
        verify(receitaRepository).save(any(ReceitaEntity.class));
    }

    @Test
    void obterReceitaFixada_comReceitaAtiva_deveRetornarReceitaFixada() {
        Long pacienteId = 1L;
        ReceitaEntity receitaFixada = new ReceitaEntity();
        receitaFixada.setFixada(true);
        receitaFixada.setUrlImagem("uploads/receita.png");
        when(receitaRepository.findByPacienteIdAndFixadaTrue(pacienteId))
                .thenReturn(Optional.of(receitaFixada));

        ReceitaEntity resultado = receitaService.obterReceitaFixada(pacienteId);

        assertTrue(resultado.isFixada());
        assertEquals("uploads/receita.png", resultado.getUrlImagem());
    }

    @Test
    void obterReceitaFixada_semReceitaAtiva_deveLancarReceitaNaoEncontrada() {
        Long pacienteId = 1L;
        when(receitaRepository.findByPacienteIdAndFixadaTrue(pacienteId)).thenReturn(Optional.empty());

        assertThrows(ReceitaNaoEncontradaException.class,
                () -> receitaService.obterReceitaFixada(pacienteId));
    }

    @Test
    void fixarReceita_extensaoInvalida_deveLancarExcecaoSemInteragirComRepositorio() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> receitaService.fixarReceita(1L, "uploads/receita.txt")
        );

        assertEquals("Formato de imagem invalido. Use JPG, JPEG ou PNG", ex.getMessage());
        verifyNoInteractions(receitaRepository);
    }

    @Test
    void fixarReceita_comPacienteInvalido_deveFalharAntesDeAcessarRepositorio() {
        assertThrows(IllegalArgumentException.class,
                () -> receitaService.fixarReceita(null, "uploads/receita.jpg"));
        verifyNoInteractions(receitaRepository);
    }
}
