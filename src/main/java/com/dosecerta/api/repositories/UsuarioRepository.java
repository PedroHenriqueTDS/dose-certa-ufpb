package com.dosecerta.api.repositories;

import com.dosecerta.api.models.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<UsuarioEntity, Long> {

    @Query("select usuario.pin from UsuarioEntity usuario where usuario.id = :userId")
    Optional<String> buscarPinPorUsuarioId(@Param("userId") Long userId);
}
