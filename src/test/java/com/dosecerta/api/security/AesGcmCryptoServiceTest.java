package com.dosecerta.api.security;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class AesGcmCryptoServiceTest {

    @Test
    void encryptEDecryptBytes_deveCifrarEDecifrarComIvAleatorio() {
        byte[] chave = new byte[32];
        for (int i = 0; i < chave.length; i++) {
            chave[i] = (byte) (i + 1);
        }
        AesGcmCryptoService service = new AesGcmCryptoService(Base64.getEncoder().encodeToString(chave));
        byte[] original = "conteudo-sensivel-receita".getBytes(StandardCharsets.UTF_8);

        byte[] cifrado1 = service.encryptBytes(original);
        byte[] cifrado2 = service.encryptBytes(original);

        assertNotNull(cifrado1);
        assertFalse(java.util.Arrays.equals(original, cifrado1));
        assertFalse(java.util.Arrays.equals(cifrado1, cifrado2));
        assertArrayEquals(original, service.decryptBytes(cifrado1));
        assertArrayEquals(original, service.decryptBytes(cifrado2));
    }

    @Test
    void encryptEDecryptString_devePreservarTextoOriginal() {
        AesGcmCryptoService service = new AesGcmCryptoService();
        String original = "Losartana 50mg";

        String cifrado = service.encryptString(original);

        assertNotNull(cifrado);
        assertTrue(cifrado.startsWith("ENC:v1:"));
        assertNotEquals(original, cifrado);
        assertEquals(original, service.decryptString(cifrado));
    }

    @Test
    void construtor_chaveTamanhoInvalido_deveLancarExcecao() {
        String chaveCurta = Base64.getEncoder().encodeToString(new byte[16]);
        assertThrows(IllegalArgumentException.class, () -> new AesGcmCryptoService(chaveCurta));
    }
}
