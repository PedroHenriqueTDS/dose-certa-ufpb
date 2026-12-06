package com.dosecerta.api.repositories;

import com.dosecerta.api.models.DoseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DoseRepository extends JpaRepository<DoseEntity, Long> {
    List<DoseEntity> findByPacienteIdOrderByHorarioProgramadoAsc(Long pacienteId);
    void deleteByPacienteId(Long pacienteId);
}
