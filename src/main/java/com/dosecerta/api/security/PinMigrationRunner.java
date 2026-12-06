package com.dosecerta.api.security;

import com.dosecerta.api.models.UsuarioEntity;
import com.dosecerta.api.repositories.UsuarioRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PinMigrationRunner implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final PinHasher pinHasher;

    public PinMigrationRunner(UsuarioRepository usuarioRepository, PinHasher pinHasher) {
        this.usuarioRepository = usuarioRepository;
        this.pinHasher = pinHasher;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (UsuarioEntity usuario : usuarioRepository.findAll()) {
            String pin = usuario.getPin();
            if (pin != null && !pinHasher.isHashed(pin)) {
                usuario.setPin(pinHasher.hash(pin));
                usuarioRepository.save(usuario);
            }
        }
    }
}
