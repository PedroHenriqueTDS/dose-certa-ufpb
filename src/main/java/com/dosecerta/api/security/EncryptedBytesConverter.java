package com.dosecerta.api.security;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class EncryptedBytesConverter implements AttributeConverter<byte[], byte[]> {

    @Override
    public byte[] convertToDatabaseColumn(byte[] attribute) {
        return AesGcmCryptoService.getInstanciaAtiva().encryptBytes(attribute);
    }

    @Override
    public byte[] convertToEntityAttribute(byte[] dbData) {
        return AesGcmCryptoService.getInstanciaAtiva().decryptBytes(dbData);
    }
}
