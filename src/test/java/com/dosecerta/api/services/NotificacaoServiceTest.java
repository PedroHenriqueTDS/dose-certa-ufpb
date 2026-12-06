package com.dosecerta.api.services;

import com.dosecerta.api.models.NotificacaoEntity;
import com.dosecerta.api.repositories.NotificacaoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificacaoServiceTest {

    @Mock
    private NotificacaoRepository notificacaoRepository;

    @InjectMocks
    private NotificacaoService notificacaoService;

    // CA01: ocultarNome = true deve gerar mensagem generica, sem o nome do medicamento
    @Test
    void agendarLembrete_ocultarNomeTrue_deveMostrarMensagemGenerica() {
        // GIVEN (Dado) - paciente 1L, medicamento "Losartana 50mg", horario futuro e privacidade ativada
        Long pacienteId = 1L;
        String nomeMedicamento = "Losartana 50mg";
        LocalDateTime horarioFuturo = LocalDateTime.now().plusHours(1);
        when(notificacaoRepository.save(any(NotificacaoEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // WHEN (Quando) - chamar agendarLembrete com ocultarNome = true
        NotificacaoEntity resultado = notificacaoService.agendarLembrete(
                pacienteId, nomeMedicamento, horarioFuturo, true);

        // THEN (Entao) - mensagem deve ser generica e nao conter o nome do remedio
        assertEquals("Hora da sua medicacao - DoseCerta", resultado.getMensagemTelaBloqueio());
        assertFalse(resultado.getMensagemTelaBloqueio().contains(nomeMedicamento),
                "O nome do medicamento nao deve aparecer na mensagem quando ocultarNome = true");
        verify(notificacaoRepository, times(1)).save(any(NotificacaoEntity.class));
    }

    // CA02: ocultarNome = false deve gerar mensagem com o nome do medicamento
    @Test
    void agendarLembrete_ocultarNomeFalse_deveMostrarMensagemComMedicamento() {
        // GIVEN (Dado) - paciente 1L, medicamento "Losartana 50mg", horario futuro e privacidade desativada
        Long pacienteId = 1L;
        String nomeMedicamento = "Losartana 50mg";
        LocalDateTime horarioFuturo = LocalDateTime.now().plusHours(1);
        when(notificacaoRepository.save(any(NotificacaoEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // WHEN (Quando) - chamar agendarLembrete com ocultarNome = false
        NotificacaoEntity resultado = notificacaoService.agendarLembrete(
                pacienteId, nomeMedicamento, horarioFuturo, false);

        // THEN (Entao) - mensagem deve conter explicitamente o nome do medicamento
        assertEquals("Hora de tomar: Losartana 50mg", resultado.getMensagemTelaBloqueio());
        verify(notificacaoRepository, times(1)).save(any(NotificacaoEntity.class));
    }

    // CA03: horario no passado deve lancar excecao e nunca chamar save
    @Test
    void agendarLembrete_horarioPassado_deveLancarExcecaoSemSalvar() {
        // GIVEN (Dado) - horario ja transcorrido (1 hora atras)
        Long pacienteId = 1L;
        String nomeMedicamento = "Losartana 50mg";
        LocalDateTime horarioPassado = LocalDateTime.now().minusHours(1);

        // WHEN (Quando) / THEN (Entao) - deve lancar excecao com mensagem correta e nunca persistir
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> notificacaoService.agendarLembrete(pacienteId, nomeMedicamento, horarioPassado, false)
        );
        assertEquals("Horario de lembrete invalido", ex.getMessage());
        verify(notificacaoRepository, never()).save(any());
    }

    // Borda CA03: horario nulo deve lancar excecao e nunca chamar save
    @Test
    void agendarLembrete_horarioNulo_deveLancarExcecaoSemSalvar() {
        // GIVEN (Dado) - horario nao informado (null)
        Long pacienteId = 1L;
        String nomeMedicamento = "Losartana 50mg";

        // WHEN (Quando) / THEN (Entao) - deve lancar excecao e nunca persistir
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> notificacaoService.agendarLembrete(pacienteId, nomeMedicamento, null, false)
        );
        assertEquals("Horario de lembrete invalido", ex.getMessage());
        verify(notificacaoRepository, never()).save(any());
    }

    // Borda CA02: nome do medicamento vazio com ocultarNome = false deve lancar excecao sem salvar
    @Test
    void agendarLembrete_ocultarNomeFalseENomeMedicamentoVazio_deveLancarExcecaoSemSalvar() {
        // GIVEN (Dado) - privacidade desativada e nome do medicamento em branco
        Long pacienteId = 1L;
        LocalDateTime horarioFuturo = LocalDateTime.now().plusHours(1);

        // WHEN (Quando) / THEN (Entao) - deve lancar excecao e nunca persistir
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> notificacaoService.agendarLembrete(pacienteId, "   ", horarioFuturo, false)
        );
        assertEquals("Nome do medicamento obrigatorio", ex.getMessage());
        verify(notificacaoRepository, never()).save(any());
    }

    @Test
    void listar_deveFiltrarPeloPaciente() {
        notificacaoService.listar(4L);
        verify(notificacaoRepository).findByPacienteIdOrderByHorarioAgendadoAsc(4L);
    }

    @Test
    void remover_lembreteDoProprioPaciente_deveExcluir() {
        NotificacaoEntity item = new NotificacaoEntity();
        item.setId(3L);
        item.setPacienteId(4L);
        when(notificacaoRepository.findById(3L)).thenReturn(Optional.of(item));
        notificacaoService.remover(3L, 4L);
        verify(notificacaoRepository).delete(item);
    }

    @Test
    void remover_lembreteDeOutroPaciente_deveNegar() {
        NotificacaoEntity item = new NotificacaoEntity();
        item.setId(3L);
        item.setPacienteId(5L);
        when(notificacaoRepository.findById(3L)).thenReturn(Optional.of(item));
        assertThrows(SecurityException.class, () -> notificacaoService.remover(3L, 4L));
        verify(notificacaoRepository, never()).delete(any());
    }

    @Test
    void marcarComoNotificada_lembreteVencido_devePersistirUmaVez() {
        NotificacaoEntity item = new NotificacaoEntity();
        item.setId(3L);
        item.setPacienteId(4L);
        item.setHorarioAgendado(LocalDateTime.now().minusMinutes(1));
        when(notificacaoRepository.findById(3L)).thenReturn(Optional.of(item));
        assertTrue(notificacaoService.marcarComoNotificada(3L, 4L));
        assertTrue(item.isNotificada());
        assertFalse(notificacaoService.marcarComoNotificada(3L, 4L));
        verify(notificacaoRepository, times(1)).save(item);
    }
}
