package com.dosecerta.api.services;

import com.dosecerta.api.repositories.UsuarioRepository;
import com.dosecerta.api.security.TokenProvider;

import java.util.regex.Pattern;

public class AuthService {

    private static final Pattern FORMATO_PIN = Pattern.compile("^\\d{4}$");

    private final UsuarioRepository usuarioRepository;
    private final TokenProvider tokenProvider;

    public AuthService(UsuarioRepository usuarioRepository, TokenProvider tokenProvider) {
        this.usuarioRepository = usuarioRepository;
        this.tokenProvider = tokenProvider;
    }

    public String autenticarComPin(Long userId, String pin) {
        validarFormatoPin(pin);
        String pinCadastrado = obterPinCadastrado(userId);
        verificarCorrespondenciaPin(pin, pinCadastrado);
        return tokenProvider.gerarToken(userId);
    }

    private void validarFormatoPin(String pin) {
        if (pin == null || !FORMATO_PIN.matcher(pin).matches()) {
            throw new IllegalArgumentException("O PIN deve conter exatamente 4 digitos numericos");
        }
    }

    private String obterPinCadastrado(Long userId) {
        return usuarioRepository.buscarPinPorUsuarioId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));
    }

    private void verificarCorrespondenciaPin(String pinInformado, String pinCadastrado) {
        if (!pinCadastrado.equals(pinInformado)) {
            throw new IllegalArgumentException("PIN incorreto");
        }
    }
}
