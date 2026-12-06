package com.dosecerta.api.controllers;

import com.dosecerta.api.models.NotificacaoEntity;
import com.dosecerta.api.security.TokenProvider;
import com.dosecerta.api.services.NotificacaoService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/notificacoes")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;
    private final TokenProvider tokenProvider;

    public NotificacaoController(NotificacaoService notificacaoService, TokenProvider tokenProvider) {
        this.notificacaoService = notificacaoService;
        this.tokenProvider = tokenProvider;
    }

    @GetMapping
    public ResponseEntity<?> listar(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        Optional<Long> pacienteId = obterPacienteAutenticado(authorization);
        return pacienteId.<ResponseEntity<?>>map(id -> ResponseEntity.ok(notificacaoService.listar(id)))
                .orElseGet(() -> ResponseEntity.status(401).body(Map.of("erro", "Token de acesso invalido ou expirado")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> remover(@PathVariable Long id,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        Optional<Long> pacienteId = obterPacienteAutenticado(authorization);
        if (pacienteId.isEmpty()) return ResponseEntity.status(401).build();
        try {
            notificacaoService.remover(id, pacienteId.get());
            return ResponseEntity.noContent().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("erro", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}/notificada")
    public ResponseEntity<?> marcarComoNotificada(@PathVariable Long id,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        Optional<Long> pacienteId = obterPacienteAutenticado(authorization);
        if (pacienteId.isEmpty()) return ResponseEntity.status(401).build();
        try {
            boolean marcadaAgora = notificacaoService.marcarComoNotificada(id, pacienteId.get());
            return ResponseEntity.ok(Map.of("marcadaAgora", marcadaAgora));
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("erro", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> agendar(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody AgendarNotificacaoRequest request
    ) {
        Optional<Long> pacienteAutenticado = obterPacienteAutenticado(authorization);
        if (pacienteAutenticado.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("erro", "Token de acesso invalido ou expirado"));
        }
        if (request.pacienteId() == null || !pacienteAutenticado.get().equals(request.pacienteId())) {
            return ResponseEntity.status(403).body(Map.of("erro", "Acesso negado para este paciente"));
        }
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

    private Optional<Long> obterPacienteAutenticado(String authorization) {
        if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return Optional.empty();
        }
        return tokenProvider.obterUsuarioId(authorization.substring(7).trim());
    }
}
