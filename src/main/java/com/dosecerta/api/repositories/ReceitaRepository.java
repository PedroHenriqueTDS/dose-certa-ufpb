package com.dosecerta.api.repositories;

import com.dosecerta.api.models.ReceitaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ReceitaRepository extends JpaRepository<ReceitaEntity, Long> {

    Optional<ReceitaEntity> findByPacienteIdAndFixadaTrue(Long pacienteId);

    void deleteByPacienteId(Long pacienteId);
}
