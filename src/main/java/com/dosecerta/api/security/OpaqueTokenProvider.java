package com.dosecerta.api.security;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class OpaqueTokenProvider implements TokenProvider {

    private static final Duration DURACAO_TOKEN = Duration.ofHours(8);
    private final SecureRandom secureRandom = new SecureRandom();
    private final ConcurrentMap<String, Sessao> sessoes = new ConcurrentHashMap<>();

    @Override
    public String gerarToken(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("Usuario invalido");
        }
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant agora = Instant.now();
        sessoes.entrySet().removeIf(entry -> !entry.getValue().expiraEm().isAfter(agora));
        sessoes.put(token, new Sessao(userId, agora.plus(DURACAO_TOKEN)));
        return token;
    }

    @Override
    public Optional<Long> obterUsuarioId(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        Sessao sessao = sessoes.get(token);
        if (sessao == null) {
            return Optional.empty();
        }
        if (!sessao.expiraEm().isAfter(Instant.now())) {
            sessoes.remove(token, sessao);
            return Optional.empty();
        }
        return Optional.of(sessao.userId());
    }

    @Override
    public void revogarTokensDoUsuario(Long userId) {
        if (userId == null) {
            return;
        }
        sessoes.entrySet().removeIf(entry -> userId.equals(entry.getValue().userId()));
    }

    private record Sessao(Long userId, Instant expiraEm) {}
}
