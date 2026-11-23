package com.dosecerta.api.services;

import com.dosecerta.api.models.DoseEntity;
import com.dosecerta.api.models.StatusDose;
import com.dosecerta.api.repositories.DoseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoseServiceTest {

    @Mock
    private DoseRepository doseRepository;

    private DoseService doseService;

    @BeforeEach
    void setUp() {
        doseService = new DoseService(doseRepository);
    }

    // CA01: Registrar dose tomada deve mudar status para CONCLUIDA e preencher horarioTomado
    @Test
    void registrarDoseTomada_dosePendente_deveConcluirEPreencherHorario() {
        // GIVEN (Dado) - DoseEntity com ID 1L e status PENDENTE
        DoseEntity dose = new DoseEntity();
        dose.setId(1L);
        dose.setStatus(StatusDose.PENDENTE);
        when(doseRepository.findById(1L)).thenReturn(Optional.of(dose));
        when(doseRepository.save(any(DoseEntity.class))).thenReturn(dose);

        // WHEN (Quando) - chamar registrarDoseTomada com o ID da dose
        doseService.registrarDoseTomada(1L);

        // THEN (Então) - status deve ser CONCLUIDA, horarioTomado não nulo e save chamado
        assertEquals(StatusDose.CONCLUIDA, dose.getStatus());
        assertNotNull(dose.getHorarioTomado());
        verify(doseRepository).save(dose);
    }

    // CA02: Adiar dose deve mudar status para ADIADA e incrementar horário em 15 minutos
    @Test
    void adiarDose_dosePendente_deveAdiarEIncrementarHorario() {
        // GIVEN (Dado) - DoseEntity com ID 1L, status PENDENTE e horário programado para 08:00
        LocalDateTime horarioOriginal = LocalDateTime.of(2024, 1, 1, 8, 0);
        DoseEntity dose = new DoseEntity();
        dose.setId(1L);
        dose.setStatus(StatusDose.PENDENTE);
        dose.setHorarioProgramado(horarioOriginal);
        when(doseRepository.findById(1L)).thenReturn(Optional.of(dose));
        when(doseRepository.save(any(DoseEntity.class))).thenReturn(dose);

        // WHEN (Quando) - chamar adiarDose com o ID da dose
        doseService.adiarDose(1L);

        // THEN (Então) - status deve ser ADIADA, horário programado deve ser 08:15 e save chamado
        assertEquals(StatusDose.ADIADA, dose.getStatus());
        assertEquals(horarioOriginal.plusMinutes(15), dose.getHorarioProgramado());
        verify(doseRepository).save(dose);
    }

    // CA03: ID inexistente deve lançar exceção sem chamar save
    @Test
    void registrarDoseTomada_idInexistente_deveLancarExcecaoSemSalvar() {
        // GIVEN (Dado) - repositório retorna Optional vazio para o ID 999L
        when(doseRepository.findById(999L)).thenReturn(Optional.empty());

        // WHEN (Quando) / THEN (Então) - deve lançar IllegalArgumentException com "Dose nao encontrada"
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> doseService.registrarDoseTomada(999L)
        );
        assertEquals("Dose nao encontrada", ex.getMessage());
        verify(doseRepository, never()).save(any());
    }
}
