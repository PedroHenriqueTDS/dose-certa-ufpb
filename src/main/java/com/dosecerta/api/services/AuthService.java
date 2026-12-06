package com.dosecerta.api.services;

import com.dosecerta.api.models.UsuarioEntity;
import com.dosecerta.api.repositories.DoseRepository;
import com.dosecerta.api.repositories.NotificacaoRepository;
import com.dosecerta.api.repositories.ReceitaRepository;
import com.dosecerta.api.repositories.UsuarioRepository;
import com.dosecerta.api.security.PinHasher;
import com.dosecerta.api.security.TokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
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
    private final DoseRepository doseRepository;
    private final NotificacaoRepository notificacaoRepository;
    private final ReceitaRepository receitaRepository;
    private final ConcurrentMap<String, AttemptWindow> tentativas = new ConcurrentHashMap<>();

    @Autowired
    public AuthService(
            UsuarioRepository usuarioRepository,
            TokenProvider tokenProvider,
            PinHasher pinHasher,
            DoseRepository doseRepository,
            NotificacaoRepository notificacaoRepository,
            ReceitaRepository receitaRepository
    ) {
        this.usuarioRepository = usuarioRepository;
        this.tokenProvider = tokenProvider;
        this.pinHasher = pinHasher;
        this.doseRepository = doseRepository;
        this.notificacaoRepository = notificacaoRepository;
        this.receitaRepository = receitaRepository;
    }

    public AuthService(UsuarioRepository usuarioRepository, TokenProvider tokenProvider, PinHasher pinHasher) {
        this(usuarioRepository, tokenProvider, pinHasher, null, null, null);
    }

    public String autenticarComPin(Long userId, String pin) {
        return autenticarComPin(userId, pin, "local");
    }

    public void cadastrarUsuario(Long userId, String pin) {
        cadastrarUsuario(userId, pin, true);
    }

    public void cadastrarUsuario(Long userId, String pin, boolean consentimento) {
        if (!consentimento) {
            throw new IllegalArgumentException("E necessario concordar com o aviso de privacidade e uso de dados");
        }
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
        usuario.setConsentimentoEm(LocalDateTime.now());
        usuarioRepository.save(usuario);
    }

    public void alterarPin(Long userId, String pinAtual, String novoPin) {
        if (userId == null || userId < 1) {
            throw new IllegalArgumentException("Usuario invalido");
        }
        validarFormatoPin(pinAtual);
        validarFormatoPin(novoPin);
        if (pinAtual.equals(novoPin)) {
            throw new IllegalArgumentException("O novo PIN deve ser diferente do atual");
        }

        UsuarioEntity usuario = usuarioRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario nao encontrado"));
        if (usuario.getPin() == null || !pinHasher.matches(pinAtual, usuario.getPin())) {
            throw new IllegalArgumentException("PIN atual incorreto");
        }

        usuario.setPin(pinHasher.hash(novoPin));
        usuarioRepository.save(usuario);
        tokenProvider.revogarTokensDoUsuario(userId);
    }

    @Transactional
    public void excluirConta(Long userId, String pinConfirmacao) {
        if (userId == null || userId < 1) {
            throw new IllegalArgumentException("Usuario invalido");
        }
        validarFormatoPin(pinConfirmacao);

        UsuarioEntity usuario = usuarioRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario nao encontrado"));
        if (usuario.getPin() == null || !pinHasher.matches(pinConfirmacao, usuario.getPin())) {
            throw new IllegalArgumentException("PIN incorreto");
        }

        if (doseRepository != null) {
            doseRepository.deleteByPacienteId(userId);
        }
        if (notificacaoRepository != null) {
            notificacaoRepository.deleteByPacienteId(userId);
        }
        if (receitaRepository != null) {
            receitaRepository.deleteByPacienteId(userId);
        }
        usuarioRepository.deleteById(userId);
        tokenProvider.revogarTokensDoUsuario(userId);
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
