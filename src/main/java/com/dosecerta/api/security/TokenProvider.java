package com.dosecerta.api.security;

public interface TokenProvider {

    String gerarToken(Long userId);
}
