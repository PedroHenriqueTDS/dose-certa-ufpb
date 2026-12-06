package com.dosecerta.api.security;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class EncryptedStringConverter implements AttributeConverter<String, String> {

    @Override
    public String convertToDatabaseColumn(String attribute) {
        return AesGcmCryptoService.getInstanciaAtiva().encryptString(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        return AesGcmCryptoService.getInstanciaAtiva().decryptString(dbData);
    }
}
