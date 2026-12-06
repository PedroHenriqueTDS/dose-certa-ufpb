package com.dosecerta.api.security;

import java.util.Optional;

public interface TokenProvider {

    String gerarToken(Long userId);

    Optional<Long> obterUsuarioId(String token);

    default void revogarTokensDoUsuario(Long userId) {}
}
