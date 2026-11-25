package com.dosecerta.api.controllers;

import java.time.LocalDateTime;

public record AgendarNotificacaoRequest(
        Long pacienteId,
        String nomeMedicamento,
        LocalDateTime horarioAgendado,
        boolean ocultarNome
) {}
