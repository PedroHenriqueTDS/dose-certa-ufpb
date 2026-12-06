package com.dosecerta.api.services;

public class TooManyLoginAttemptsException extends RuntimeException {
    public TooManyLoginAttemptsException() {
        super("Muitas tentativas de acesso. Aguarde 15 minutos e tente novamente.");
    }
}
