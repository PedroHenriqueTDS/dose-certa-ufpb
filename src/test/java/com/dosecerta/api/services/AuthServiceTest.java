package com.dosecerta.api.services;

import com.dosecerta.api.models.UsuarioEntity;
import com.dosecerta.api.repositories.UsuarioRepository;
import com.dosecerta.api.security.PinHasher;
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

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private TokenProvider tokenProvider;

    private PinHasher pinHasher;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        pinHasher = new PinHasher();
        authService = new AuthService(usuarioRepository, tokenProvider, pinHasher);
    }

    @Test
    void autenticarComPin_pinLegadoCorreto_deveMigrarHashEEmitirToken() {
        UsuarioEntity usuario = usuario("1234");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(tokenProvider.gerarToken(1L)).thenReturn("token");

        assertEquals("token", authService.autenticarComPin(1L, "1234", "client-a"));

        assertTrue(pinHasher.isHashed(usuario.getPin()));
        assertTrue(pinHasher.matches("1234", usuario.getPin()));
        verify(usuarioRepository).save(usuario);
        verify(tokenProvider).gerarToken(1L);
    }

    @Test
    void autenticarComPin_pinHashCorreto_deveEmitirTokenSemRehash() {
        UsuarioEntity usuario = usuario(pinHasher.hash("1234"));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(usuario));
        when(tokenProvider.gerarToken(2L)).thenReturn("token-2");

        assertEquals("token-2", authService.autenticarComPin(2L, "1234", "client-b"));

        verify(usuarioRepository, never()).save(any());
        verify(tokenProvider).gerarToken(2L);
    }

    @Test
    void autenticarComPin_pinIncorreto_deveRecusar() {
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(usuario(pinHasher.hash("1234"))));

        assertThrows(IllegalArgumentException.class,
                () -> authService.autenticarComPin(3L, "9999", "client-c"));

        verify(tokenProvider, never()).gerarToken(any());
    }

    @Test
    void autenticarComPin_quintaFalhaBloqueiaNovasTentativasPorClienteEUsuario() {
        when(usuarioRepository.findById(4L)).thenReturn(Optional.of(usuario(pinHasher.hash("1234"))));

        for (int i = 0; i < 5; i++) {
            assertThrows(IllegalArgumentException.class,
                    () -> authService.autenticarComPin(4L, "9999", "client-limit"));
        }

        assertThrows(TooManyLoginAttemptsException.class,
                () -> authService.autenticarComPin(4L, "1234", "client-limit"));
        verify(usuarioRepository, times(5)).findById(4L);
        verify(tokenProvider, never()).gerarToken(any());
    }

    @Test
    void autenticarComPin_pinFormatoInvalido_deveFalharAntesDeConsultarRepositorio() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.autenticarComPin(5L, "12a", "client-d"));
        verifyNoInteractions(usuarioRepository, tokenProvider);
    }

    private UsuarioEntity usuario(String pin) {
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(1L);
        usuario.setPin(pin);
        return usuario;
    }
}
