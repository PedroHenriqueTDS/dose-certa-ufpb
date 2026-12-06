package com.dosecerta.api.security;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

@Component
public class AesGcmCryptoService {

    private static final String TRANSFORMACAO = "AES/GCM/NoPadding";
    private static final String PREFIXO_STRING = "ENC:v1:";
    private static final byte[] MAGIC_BYTES = new byte[]{'D', 'C', 'E', '1'};
    private static final int IV_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final int KEY_BYTES = 32;

    private static final SecretKey CHAVE_DEV_PADRAO = derivarChaveDev();
    private static volatile AesGcmCryptoService instanciaAtiva;

    private final SecretKey secretKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public AesGcmCryptoService(
            @Value("${dosecerta.security.encryption-key:}") String chaveBase64
    ) {
        this.secretKey = resolverChave(chaveBase64);
    }

    public AesGcmCryptoService() {
        this.secretKey = CHAVE_DEV_PADRAO;
    }

    @PostConstruct
    void registrarInstanciaAtiva() {
        instanciaAtiva = this;
    }

    public static AesGcmCryptoService getInstanciaAtiva() {
        AesGcmCryptoService atual = instanciaAtiva;
        if (atual != null) {
            return atual;
        }
        return new AesGcmCryptoService();
    }

    public byte[] encryptBytes(byte[] plain) {
        if (plain == null) {
            return null;
        }
        byte[] iv = new byte[IV_BYTES];
        secureRandom.nextBytes(iv);
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMACAO);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(TAG_BITS, iv));
            byte[] encrypted = cipher.doFinal(plain);
            ByteBuffer buffer = ByteBuffer.allocate(MAGIC_BYTES.length + IV_BYTES + encrypted.length);
            buffer.put(MAGIC_BYTES);
            buffer.put(iv);
            buffer.put(encrypted);
            return buffer.array();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao criptografar dados em repouso", e);
        }
    }

    public byte[] decryptBytes(byte[] payload) {
        if (payload == null) {
            return null;
        }
        if (!temCabecalhoCifrado(payload)) {
            return payload;
        }
        byte[] iv = Arrays.copyOfRange(payload, MAGIC_BYTES.length, MAGIC_BYTES.length + IV_BYTES);
        byte[] encrypted = Arrays.copyOfRange(payload, MAGIC_BYTES.length + IV_BYTES, payload.length);
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMACAO);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(TAG_BITS, iv));
            return cipher.doFinal(encrypted);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao descriptografar dados em repouso", e);
        }
    }

    public String encryptString(String plain) {
        if (plain == null) {
            return null;
        }
        byte[] encrypted = encryptBytes(plain.getBytes(StandardCharsets.UTF_8));
        return PREFIXO_STRING + Base64.getEncoder().encodeToString(encrypted);
    }

    public String decryptString(String stored) {
        if (stored == null) {
            return null;
        }
        if (!stored.startsWith(PREFIXO_STRING)) {
            return stored;
        }
        byte[] raw = Base64.getDecoder().decode(stored.substring(PREFIXO_STRING.length()));
        return new String(decryptBytes(raw), StandardCharsets.UTF_8);
    }

    private boolean temCabecalhoCifrado(byte[] payload) {
        if (payload.length <= MAGIC_BYTES.length + IV_BYTES) {
            return false;
        }
        for (int i = 0; i < MAGIC_BYTES.length; i++) {
            if (payload[i] != MAGIC_BYTES[i]) {
                return false;
            }
        }
        return true;
    }

    private static SecretKey resolverChave(String chaveBase64) {
        if (chaveBase64 == null || chaveBase64.isBlank()) {
            return CHAVE_DEV_PADRAO;
        }
        byte[] decoded = Base64.getDecoder().decode(chaveBase64.trim());
        if (decoded.length != KEY_BYTES) {
            throw new IllegalArgumentException("APP_ENCRYPTION_KEY deve conter exatamente 32 bytes (256 bits) em Base64");
        }
        return new SecretKeySpec(decoded, "AES");
    }

    private static SecretKey derivarChaveDev() {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest("dosecerta-local-dev-aes256-key".getBytes(StandardCharsets.UTF_8));
            return new SecretKeySpec(hash, "AES");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponivel", e);
        }
    }
}
