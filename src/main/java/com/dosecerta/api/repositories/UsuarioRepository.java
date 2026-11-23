package com.dosecerta.api.repositories;

import org.springframework.data.repository.Repository;
import java.util.Optional;

public interface UsuarioRepository extends Repository<Object, Long> {

    Optional<String> buscarPinPorUsuarioId(Long userId);
}
