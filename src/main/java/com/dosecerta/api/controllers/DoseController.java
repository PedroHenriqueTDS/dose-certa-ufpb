package com.dosecerta.api.controllers;

import com.dosecerta.api.services.DoseService;
import com.dosecerta.api.security.TokenProvider;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/doses")
public class DoseController {

    private final DoseService doseService;
    private final TokenProvider tokenProvider;

    public DoseController(DoseService doseService, TokenProvider tokenProvider) {
        this.doseService = doseService;
        this.tokenProvider = tokenProvider;
    }

    public record NovaDoseRequest(String medicamento, LocalDateTime horarioProgramado) {}

    @GetMapping
    public ResponseEntity<?> listar(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization
    ) {
        Optional<Long> pacienteId = obterPacienteAutenticado(authorization);
        if (pacienteId.isEmpty()) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(doseService.listarDoses(pacienteId.get()));
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(
            @RequestBody NovaDoseRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization
    ) {
        Optional<Long> pacienteId = obterPacienteAutenticado(authorization);
        if (pacienteId.isEmpty()) return ResponseEntity.status(401).build();
        try {
            return ResponseEntity.ok(doseService.cadastrarDose(pacienteId.get(), request.medicamento(), request.horarioProgramado()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/concluir")
    public ResponseEntity<?> concluir(
            @PathVariable Long id,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization
    ) {
        Optional<Long> pacienteId = obterPacienteAutenticado(authorization);
        if (pacienteId.isEmpty()) return ResponseEntity.status(401).build();
        try {
            doseService.registrarDoseTomada(id, pacienteId.get());
            return ResponseEntity.ok().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("erro", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/adiar")
    public ResponseEntity<?> adiar(
            @PathVariable Long id,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization
    ) {
        Optional<Long> pacienteId = obterPacienteAutenticado(authorization);
        if (pacienteId.isEmpty()) return ResponseEntity.status(401).build();
        try {
            doseService.adiarDose(id, pacienteId.get());
            return ResponseEntity.ok().build();
        } catch (SecurityException e) {
            return ResponseEntity.status(403).body(Map.of("erro", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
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
