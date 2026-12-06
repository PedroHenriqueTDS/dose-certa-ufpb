package com.dosecerta.api.services;

import com.dosecerta.api.models.UsuarioEntity;
import com.dosecerta.api.repositories.DoseRepository;
import com.dosecerta.api.repositories.NotificacaoRepository;
import com.dosecerta.api.repositories.ReceitaRepository;
import com.dosecerta.api.repositories.UsuarioRepository;
import com.dosecerta.api.security.PinHasher;
import com.dosecerta.api.security.TokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private TokenProvider tokenProvider;
    @Mock private DoseRepository doseRepository;
    @Mock private NotificacaoRepository notificacaoRepository;
    @Mock private ReceitaRepository receitaRepository;

    private PinHasher pinHasher;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        pinHasher = new PinHasher();
        authService = new AuthService(
                usuarioRepository, tokenProvider, pinHasher,
                doseRepository, notificacaoRepository, receitaRepository);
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

    @Test
    void cadastrarUsuario_semConsentimento_deveRecusar() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.cadastrarUsuario(10L, "1234", false));
        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void cadastrarUsuario_comConsentimento_deveGravarConsentimentoEHash() {
        when(usuarioRepository.existsById(10L)).thenReturn(false);

        authService.cadastrarUsuario(10L, "1234", true);

        ArgumentCaptor<UsuarioEntity> captor = ArgumentCaptor.forClass(UsuarioEntity.class);
        verify(usuarioRepository).save(captor.capture());
        UsuarioEntity salvo = captor.getValue();
        assertEquals(10L, salvo.getId());
        assertTrue(pinHasher.isHashed(salvo.getPin()));
        assertNotNull(salvo.getConsentimentoEm());
    }

    @Test
    void alterarPin_pinAtualCorreto_deveAtualizarHashERevogarTokens() {
        UsuarioEntity usuario = usuario(pinHasher.hash("1234"));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        authService.alterarPin(1L, "1234", "5678");

        assertTrue(pinHasher.matches("5678", usuario.getPin()));
        verify(usuarioRepository).save(usuario);
        verify(tokenProvider).revogarTokensDoUsuario(1L);
    }

    @Test
    void alterarPin_pinAtualIncorreto_deveRecusar() {
        UsuarioEntity usuario = usuario(pinHasher.hash("1234"));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        assertThrows(IllegalArgumentException.class,
                () -> authService.alterarPin(1L, "9999", "5678"));
        verify(usuarioRepository, never()).save(any());
        verify(tokenProvider, never()).revogarTokensDoUsuario(any());
    }

    @Test
    void excluirConta_pinCorreto_deveRemoverTodosOsDadosERevogarTokens() {
        UsuarioEntity usuario = usuario(pinHasher.hash("1234"));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

        authService.excluirConta(1L, "1234");

        verify(doseRepository).deleteByPacienteId(1L);
        verify(notificacaoRepository).deleteByPacienteId(1L);
        verify(receitaRepository).deleteByPacienteId(1L);
        verify(usuarioRepository).deleteById(1L);
        verify(tokenProvider).revogarTokensDoUsuario(1L);
    }

    private UsuarioEntity usuario(String pin) {
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(1L);
        usuario.setPin(pin);
        return usuario;
    }
}
