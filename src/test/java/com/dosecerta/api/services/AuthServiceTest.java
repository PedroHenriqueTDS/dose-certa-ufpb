package com.dosecerta.api.services;

import com.dosecerta.api.repositories.UsuarioRepository;
import com.dosecerta.api.security.TokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private TokenProvider tokenProvider;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(usuarioRepository, tokenProvider);
    }

    // CA01: PIN correto deve retornar o token gerado pelo TokenProvider
    @Test
    void autenticarComPin_pinCorreto_deveRetornarToken() {
        // GIVEN (Dado) - usuário 1L com PIN "1234" cadastrado e token esperado configurado
        Long userId = 1L;
        String pin = "1234";
        String tokenEsperado = "jwt.token.gerado";
        when(usuarioRepository.buscarPinPorUsuarioId(userId)).thenReturn(Optional.of(pin));
        when(tokenProvider.gerarToken(userId)).thenReturn(tokenEsperado);

        // WHEN (Quando) - autenticar com o PIN correto
        String tokenRetornado = authService.autenticarComPin(userId, pin);

        // THEN (Então) - deve retornar o token e ter chamado o TokenProvider
        assertEquals(tokenEsperado, tokenRetornado);
        verify(tokenProvider).gerarToken(userId);
    }

    // CA02: PIN incorreto deve lançar exceção e não chamar TokenProvider
    @Test
    void autenticarComPin_pinIncorreto_deveLancarExcecaoSemChamarToken() {
        // GIVEN (Dado) - usuário 1L com PIN "1234" cadastrado, mas informando "9999"
        Long userId = 1L;
        String pinCadastrado = "1234";
        String pinInformado = "9999";
        when(usuarioRepository.buscarPinPorUsuarioId(userId)).thenReturn(Optional.of(pinCadastrado));

        // WHEN (Quando) / THEN (Então) - deve lançar IllegalArgumentException com mensagem "PIN incorreto"
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.autenticarComPin(userId, pinInformado)
        );
        assertEquals("PIN incorreto", ex.getMessage());
        verify(tokenProvider, never()).gerarToken(any());
    }

    // CA03: PIN com formato inválido deve lançar exceção sem interagir com nenhum mock
    @Test
    void autenticarComPin_pinFormatoInvalido_deveLancarExcecaoSemInteragirComMocks() {
        // GIVEN (Dado) - PIN "12a" que não contém 4 dígitos numéricos
        Long userId = 1L;
        String pinInvalido = "12a";

        // WHEN (Quando) / THEN (Então) - deve lançar exceção com mensagem de formato inválido
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.autenticarComPin(userId, pinInvalido)
        );
        assertEquals("O PIN deve conter exatamente 4 digitos numericos", ex.getMessage());
        verifyNoInteractions(usuarioRepository, tokenProvider);
    }
}
