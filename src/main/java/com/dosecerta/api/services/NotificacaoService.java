package com.dosecerta.api.services;

import com.dosecerta.api.models.NotificacaoEntity;
import com.dosecerta.api.repositories.NotificacaoRepository;
import java.time.LocalDateTime;

public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;

    public NotificacaoService(NotificacaoRepository notificacaoRepository) {
        this.notificacaoRepository = notificacaoRepository;
    }

    public NotificacaoEntity agendarLembrete(Long pacienteId, String nomeMedicamento,
                                             LocalDateTime horarioAgendado, boolean ocultarNome) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
