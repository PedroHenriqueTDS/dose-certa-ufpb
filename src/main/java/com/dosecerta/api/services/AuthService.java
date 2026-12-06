package com.dosecerta.api.services;

import com.dosecerta.api.models.UsuarioEntity;
import com.dosecerta.api.repositories.UsuarioRepository;
import com.dosecerta.api.security.PinHasher;
import com.dosecerta.api.security.TokenProvider;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.regex.Pattern;

@Service
public class AuthService {

    private static final Pattern FORMATO_PIN = Pattern.compile("^\\d{4}$");
    private static final int MAX_TENTATIVAS = 5;
    private static final Duration JANELA_TENTATIVAS = Duration.ofMinutes(15);

    private final UsuarioRepository usuarioRepository;
    private final TokenProvider tokenProvider;
    private final PinHasher pinHasher;
    private final ConcurrentMap<String, AttemptWindow> tentativas = new ConcurrentHashMap<>();

    public AuthService(UsuarioRepository usuarioRepository, TokenProvider tokenProvider, PinHasher pinHasher) {
        this.usuarioRepository = usuarioRepository;
        this.tokenProvider = tokenProvider;
        this.pinHasher = pinHasher;
    }

    public String autenticarComPin(Long userId, String pin) {
        return autenticarComPin(userId, pin, "local");
    }

    public void cadastrarUsuario(Long userId, String pin) {
        validarFormatoPin(pin);
        if (userId == null || userId < 1) {
            throw new IllegalArgumentException("O identificador deve ser um numero positivo");
        }
        if (usuarioRepository.existsById(userId)) {
            throw new IllegalStateException("Este identificador ja esta em uso");
        }
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setId(userId);
        usuario.setPin(pinHasher.hash(pin));
        usuarioRepository.save(usuario);
    }

    public String autenticarComPin(Long userId, String pin, String clientKey) {
        validarFormatoPin(pin);
        if (userId == null || userId < 1) {
            throw new IllegalArgumentException("Credenciais invalidas");
        }

        Instant agora = Instant.now();
        tentativas.entrySet().removeIf(entry -> !entry.getValue().expiraEm().isAfter(agora));
        String chaveTentativa = (clientKey == null || clientKey.isBlank() ? "unknown" : clientKey)
                + ":" + userId;
        verificarLimiteTentativas(chaveTentativa, agora);

        UsuarioEntity usuario = usuarioRepository.findById(userId).orElse(null);
        if (usuario == null || usuario.getPin() == null || !pinHasher.matches(pin, usuario.getPin())) {
            registrarFalha(chaveTentativa, agora);
            throw new IllegalArgumentException("Credenciais invalidas");
        }

        // Migrates legacy plaintext PINs after a successful authentication.
        if (!pinHasher.isHashed(usuario.getPin())) {
            usuario.setPin(pinHasher.hash(pin));
            usuarioRepository.save(usuario);
        }
        tentativas.remove(chaveTentativa);
        return tokenProvider.gerarToken(userId);
    }

    private void validarFormatoPin(String pin) {
        if (pin == null || !FORMATO_PIN.matcher(pin).matches()) {
            throw new IllegalArgumentException("O PIN deve conter exatamente 4 digitos numericos");
        }
    }

    private void verificarLimiteTentativas(String chave, Instant agora) {
        AttemptWindow janela = tentativas.get(chave);
        if (janela == null) return;
        if (janela.bloqueadoAte() != null && janela.bloqueadoAte().isAfter(agora)) {
            throw new TooManyLoginAttemptsException();
        }
        if (!janela.iniciadaEm().plus(JANELA_TENTATIVAS).isAfter(agora)) {
            tentativas.remove(chave, janela);
        }
    }

    private void registrarFalha(String chave, Instant agora) {
        tentativas.compute(chave, (ignored, atual) -> {
            if (atual == null || !atual.iniciadaEm().plus(JANELA_TENTATIVAS).isAfter(agora)) {
                return new AttemptWindow(1, agora, agora.plus(JANELA_TENTATIVAS));
            }
            int falhas = atual.falhas() + 1;
            Instant bloqueio = falhas >= MAX_TENTATIVAS ? agora.plus(JANELA_TENTATIVAS) : atual.bloqueadoAte();
            Instant expiraEm = falhas >= MAX_TENTATIVAS ? bloqueio : atual.expiraEm();
            return new AttemptWindow(falhas, atual.iniciadaEm(), expiraEm, bloqueio);
        });
    }

    private record AttemptWindow(int falhas, Instant iniciadaEm, Instant expiraEm, Instant bloqueio) {
        private AttemptWindow(int falhas, Instant iniciadaEm, Instant expiraEm) {
            this(falhas, iniciadaEm, expiraEm, falhas >= MAX_TENTATIVAS ? expiraEm : null);
        }

        private Instant bloqueadoAte() { return bloqueio; }
    }
}
