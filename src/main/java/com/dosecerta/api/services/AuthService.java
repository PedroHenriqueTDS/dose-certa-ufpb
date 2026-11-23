package com.dosecerta.api.services;

import com.dosecerta.api.repositories.UsuarioRepository;
import com.dosecerta.api.security.TokenProvider;

public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final TokenProvider tokenProvider;

    public AuthService(UsuarioRepository usuarioRepository, TokenProvider tokenProvider) {
        this.usuarioRepository = usuarioRepository;
        this.tokenProvider = tokenProvider;
    }

    public String autenticarComPin(Long userId, String pin) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
