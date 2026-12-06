package com.dosecerta.api.controllers;

import com.dosecerta.api.models.ReceitaEntity;
import com.dosecerta.api.security.TokenProvider;
import com.dosecerta.api.services.ReceitaNaoEncontradaException;
import com.dosecerta.api.services.ReceitaService;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/receitas")
public class ReceitaController {

    private final ReceitaService receitaService;
    private final TokenProvider tokenProvider;

    public ReceitaController(ReceitaService receitaService, TokenProvider tokenProvider) {
        this.receitaService = receitaService;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping(value = "/fixar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> fixarFoto(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestParam Long pacienteId,
            @RequestPart("foto") MultipartFile foto
    ) {
        Optional<ResponseEntity<Map<String, String>>> acesso = validarAcesso(authorization, pacienteId);
        if (acesso.isPresent()) {
            return acesso.get();
        }
        try {
            ReceitaEntity receita = receitaService.fixarReceita(pacienteId, foto.getBytes());
            return ResponseEntity.status(HttpStatus.CREATED).body(receita);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Nao foi possivel ler a imagem enviada"));
        }
    }

    @PostMapping(value = "/fixar", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> fixarLink(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody FixarReceitaRequest request
    ) {
        Optional<ResponseEntity<Map<String, String>>> acesso =
                validarAcesso(authorization, request.pacienteId());
        if (acesso.isPresent()) {
            return acesso.get();
        }
        try {
            ReceitaEntity receita = receitaService.fixarReceita(request.pacienteId(), request.urlImagem());
            return ResponseEntity.status(HttpStatus.CREATED).body(receita);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/paciente/{pacienteId}/fixada")
    public ResponseEntity<?> obterFixada(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long pacienteId
    ) {
        Optional<ResponseEntity<Map<String, String>>> acesso = validarAcesso(authorization, pacienteId);
        if (acesso.isPresent()) {
            return acesso.get();
        }
        try {
            return ResponseEntity.ok(receitaService.obterReceitaFixada(pacienteId));
        } catch (ReceitaNaoEncontradaException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    @GetMapping("/paciente/{pacienteId}/fixada/imagem")
    public ResponseEntity<?> obterImagemFixada(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long pacienteId
    ) {
        Optional<ResponseEntity<Map<String, String>>> acesso = validarAcesso(authorization, pacienteId);
        if (acesso.isPresent()) {
            return acesso.get();
        }
        try {
            ReceitaEntity receita = receitaService.obterReceitaFixada(pacienteId);
            if (receita.getImagem() == null || receita.getTipoImagem() == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("erro", "A receita fixada nao possui uma foto armazenada"));
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(receita.getTipoImagem()))
                    .cacheControl(CacheControl.noStore())
                    .header("X-Content-Type-Options", "nosniff")
                    .body(receita.getImagem());
        } catch (ReceitaNaoEncontradaException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
        }
    }

    private Optional<ResponseEntity<Map<String, String>>> validarAcesso(
            String authorization,
            Long pacienteId
    ) {
        if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return Optional.of(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token de acesso invalido ou expirado")));
        }
        String token = authorization.substring(7).trim();
        Optional<Long> userId = tokenProvider.obterUsuarioId(token);
        if (userId.isEmpty()) {
            return Optional.of(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Token de acesso invalido ou expirado")));
        }
        if (!userId.get().equals(pacienteId)) {
            return Optional.of(ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("erro", "Acesso negado para este paciente")));
        }
        return Optional.empty();
    }
}
