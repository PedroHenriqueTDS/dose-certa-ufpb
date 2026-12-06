package com.dosecerta.api.security;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class OpaqueTokenProviderTest {

    private final OpaqueTokenProvider tokenProvider = new OpaqueTokenProvider();

    @Test
    void gerarToken_deveAssociarTokenAoUsuario() {
        String token = tokenProvider.gerarToken(42L);

        assertEquals(Optional.of(42L), tokenProvider.obterUsuarioId(token));
    }

    @Test
    void obterUsuarioId_tokenDesconhecido_deveRetornarVazio() {
        assertFalse(tokenProvider.obterUsuarioId("token-inexistente").isPresent());
    }

    @Test
    void obterUsuarioId_tokenVazio_deveRetornarVazio() {
        assertFalse(tokenProvider.obterUsuarioId(" ").isPresent());
    }
}
