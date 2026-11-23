package com.dosecerta.api.repositories;

import com.dosecerta.api.models.DoseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoseRepository extends JpaRepository<DoseEntity, Long> {}
