package com.dosecerta.api.services;

import com.dosecerta.api.models.NotificacaoEntity;
import com.dosecerta.api.repositories.NotificacaoRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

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
        if (pacienteId == null || pacienteId <= 0) throw new IllegalArgumentException("Paciente invalido");
        validarHorarioAgendamento(horarioAgendado);
        validarNomeMedicamento(nomeMedicamento, ocultarNome);
        String mensagem = gerarMensagemTelaBloqueio(nomeMedicamento, ocultarNome);
        NotificacaoEntity notificacao = construirNotificacao(pacienteId, horarioAgendado, ocultarNome, mensagem);
        notificacao.setNomeMedicamento(nomeMedicamento == null ? null : nomeMedicamento.trim());
        return notificacaoRepository.save(notificacao);
    }

    public List<NotificacaoEntity> listar(Long pacienteId) {
        return notificacaoRepository.findByPacienteIdOrderByHorarioAgendadoAsc(pacienteId);
    }

    public void remover(Long id, Long pacienteId) {
        NotificacaoEntity notificacao = buscarDoPaciente(id, pacienteId);
        notificacaoRepository.delete(notificacao);
    }

    public boolean marcarComoNotificada(Long id, Long pacienteId) {
        NotificacaoEntity notificacao = buscarDoPaciente(id, pacienteId);
        if (notificacao.isNotificada()) return false;
        if (notificacao.getHorarioAgendado().isAfter(LocalDateTime.now()))
            throw new IllegalArgumentException("O lembrete ainda nao venceu");
        notificacao.setNotificada(true);
        notificacaoRepository.save(notificacao);
        return true;
    }

    private NotificacaoEntity buscarDoPaciente(Long id, Long pacienteId) {
        NotificacaoEntity notificacao = notificacaoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lembrete nao encontrado"));
        if (pacienteId == null || !pacienteId.equals(notificacao.getPacienteId()))
            throw new SecurityException("Acesso negado para este lembrete");
        return notificacao;
    }

    private void validarHorarioAgendamento(LocalDateTime horarioAgendado) {
        if (horarioAgendado == null || !horarioAgendado.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Horario de lembrete invalido");
        }
    }

    private void validarNomeMedicamento(String nomeMedicamento, boolean ocultarNome) {
        if (nomeMedicamento != null && nomeMedicamento.trim().length() > 120) {
            throw new IllegalArgumentException("Nome do medicamento deve ter ate 120 caracteres");
        }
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
