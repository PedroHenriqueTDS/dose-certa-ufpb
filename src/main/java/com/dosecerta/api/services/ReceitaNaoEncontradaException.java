package com.dosecerta.api.services;

public class ReceitaNaoEncontradaException extends RuntimeException {

    public ReceitaNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}
