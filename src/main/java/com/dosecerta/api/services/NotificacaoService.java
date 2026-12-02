package com.dosecerta.api.services;

import com.dosecerta.api.models.NotificacaoEntity;
import com.dosecerta.api.repositories.NotificacaoRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class NotificacaoService {

    private static final String MENSAGEM_PRIVACIDADE = "Hora da sua medicacao - DoseCerta";
    private static final String PREFIXO_MENSAGEM_PUBLICA = "Hora de tomar: ";

    private final NotificacaoRepository notificacaoRepository;

    public NotificacaoService(NotificacaoRepository notificacaoRepository) {
        this.notificacaoRepository = notificacaoRepository;
    }

    public NotificacaoEntity agendarLembrete(Long pacienteId, String nomeMedicamento,
                                             LocalDateTime horarioAgendado, boolean ocultarNome) {
        validarHorarioAgendamento(horarioAgendado);
        validarNomeMedicamento(nomeMedicamento, ocultarNome);
        String mensagem = gerarMensagemTelaBloqueio(nomeMedicamento, ocultarNome);
        NotificacaoEntity notificacao = construirNotificacao(pacienteId, horarioAgendado, ocultarNome, mensagem);
        return notificacaoRepository.save(notificacao);
    }

    private void validarHorarioAgendamento(LocalDateTime horarioAgendado) {
        if (horarioAgendado == null || !horarioAgendado.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Horario de lembrete invalido");
        }
    }

    private void validarNomeMedicamento(String nomeMedicamento, boolean ocultarNome) {
        if (!ocultarNome && (nomeMedicamento == null || nomeMedicamento.isBlank())) {
            throw new IllegalArgumentException("Nome do medicamento obrigatorio");
        }
    }

    private String gerarMensagemTelaBloqueio(String nomeMedicamento, boolean ocultarNome) {
        if (ocultarNome) {
            return MENSAGEM_PRIVACIDADE;
        }
        return PREFIXO_MENSAGEM_PUBLICA + nomeMedicamento;
    }

    private NotificacaoEntity construirNotificacao(Long pacienteId, LocalDateTime horarioAgendado,
                                                   boolean ocultarNome, String mensagem) {
        NotificacaoEntity notificacao = new NotificacaoEntity();
        notificacao.setPacienteId(pacienteId);
        notificacao.setHorarioAgendado(horarioAgendado);
        notificacao.setOcultarNome(ocultarNome);
        notificacao.setMensagemTelaBloqueio(mensagem);
        return notificacao;
    }
}
