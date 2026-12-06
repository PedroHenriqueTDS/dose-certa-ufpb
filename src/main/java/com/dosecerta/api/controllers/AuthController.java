package com.dosecerta.api.controllers;

import com.dosecerta.api.security.TokenProvider;
import com.dosecerta.api.services.AuthService;
import com.dosecerta.api.services.TooManyLoginAttemptsException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    public record RegisterRequest(Long userId, String pin, Boolean consentimento) {}
    public record AlterarPinRequest(String pinAtual, String novoPin) {}
    public record ExcluirContaRequest(String pin) {}

    private final AuthService authService;
    private final TokenProvider tokenProvider;

    public AuthController(AuthService authService, TokenProvider tokenProvider) {
        this.authService = authService;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest request,
                                                     HttpServletRequest httpRequest) {
        try {
            String token = authService.autenticarComPin(
                    request.userId(), request.pin(), httpRequest.getRemoteAddr());
            return ResponseEntity.ok(Map.of("token", token));
        } catch (TooManyLoginAttemptsException e) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("erro", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            boolean consentiu = Boolean.TRUE.equals(request.consentimento());
            authService.cadastrarUsuario(request.userId(), request.pin(), consentiu);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("userId", request.userId(), "message", "Conta criada com sucesso"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erro", e.getMessage()));
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("erro", "Este identificador ja esta em uso"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @PatchMapping("/pin")
    public ResponseEntity<Map<String, String>> alterarPin(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody AlterarPinRequest request
    ) {
        Optional<Long> userId = obterUsuarioAutenticado(authorization);
        if (userId.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token de acesso invalido ou expirado"));
        }
        try {
            authService.alterarPin(userId.get(), request.pinAtual(), request.novoPin());
            return ResponseEntity.ok(Map.of("message", "PIN alterado com sucesso"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @DeleteMapping("/account")
    public ResponseEntity<Map<String, String>> excluirConta(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody ExcluirContaRequest request
    ) {
        Optional<Long> userId = obterUsuarioAutenticado(authorization);
        if (userId.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token de acesso invalido ou expirado"));
        }
        try {
            authService.excluirConta(userId.get(), request.pin());
            return ResponseEntity.ok(Map.of("message", "Conta e dados excluidos permanentemente"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    private Optional<Long> obterUsuarioAutenticado(String authorization) {
        if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return Optional.empty();
        }
        return tokenProvider.obterUsuarioId(authorization.substring(7).trim());
    }
}
