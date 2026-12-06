package com.dosecerta.api.repositories;

import com.dosecerta.api.models.NotificacaoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificacaoRepository extends JpaRepository<NotificacaoEntity, Long> {
    List<NotificacaoEntity> findByPacienteIdOrderByHorarioAgendadoAsc(Long pacienteId);
    void deleteByPacienteId(Long pacienteId);
}
