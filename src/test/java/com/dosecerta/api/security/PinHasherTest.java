package com.dosecerta.api.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PinHasherTest {

    private final PinHasher pinHasher = new PinHasher();

    @Test
    void hash_geraValorNaoReversivelEConferePin() {
        String hash = pinHasher.hash("1234");

        assertNotEquals("1234", hash);
        assertTrue(pinHasher.isHashed(hash));
        assertTrue(pinHasher.matches("1234", hash));
        assertFalse(pinHasher.matches("9999", hash));
    }

    @Test
    void hash_usaSaltDiferenteParaMesmoPin() {
        assertNotEquals(pinHasher.hash("1234"), pinHasher.hash("1234"));
    }
}
