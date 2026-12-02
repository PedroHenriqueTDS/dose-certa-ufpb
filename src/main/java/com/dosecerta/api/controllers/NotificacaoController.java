package com.dosecerta.api.controllers;

import com.dosecerta.api.models.NotificacaoEntity;
import com.dosecerta.api.services.NotificacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/notificacoes")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @PostMapping
    public ResponseEntity<?> agendar(@RequestBody AgendarNotificacaoRequest request) {
        try {
            NotificacaoEntity agendada = notificacaoService.agendarLembrete(
                    request.pacienteId(),
                    request.nomeMedicamento(),
                    request.horarioAgendado(),
                    request.ocultarNome()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(agendada);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }
}
