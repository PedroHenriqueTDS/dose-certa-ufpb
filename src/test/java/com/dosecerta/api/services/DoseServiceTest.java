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
import static org.mockito.ArgumentMatchers.eq;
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
        dose.setPacienteId(7L);
        dose.setStatus(StatusDose.PENDENTE);
        when(doseRepository.findById(1L)).thenReturn(Optional.of(dose));
        when(doseRepository.save(any(DoseEntity.class))).thenReturn(dose);

        // WHEN (Quando) - chamar registrarDoseTomada com o ID da dose
        doseService.registrarDoseTomada(1L, 7L);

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
        dose.setPacienteId(7L);
        dose.setStatus(StatusDose.PENDENTE);
        dose.setHorarioProgramado(horarioOriginal);
        when(doseRepository.findById(1L)).thenReturn(Optional.of(dose));
        when(doseRepository.save(any(DoseEntity.class))).thenReturn(dose);

        // WHEN (Quando) - chamar adiarDose com o ID da dose
        doseService.adiarDose(1L, 7L);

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
            () -> doseService.registrarDoseTomada(999L, 7L)
        );
        assertEquals("Dose nao encontrada", ex.getMessage());
        verify(doseRepository, never()).save(any());
    }

    @Test
    void registrarDoseTomada_doseDeOutroPaciente_deveNegarSemSalvar() {
        DoseEntity dose = new DoseEntity();
        dose.setId(2L);
        dose.setPacienteId(8L);
        when(doseRepository.findById(2L)).thenReturn(Optional.of(dose));

        assertThrows(SecurityException.class, () -> doseService.registrarDoseTomada(2L, 7L));
        verify(doseRepository, never()).save(any());
    }

    @Test
    void cadastrarDose_deveAssociarPacienteEIniciarPendente() {
        LocalDateTime horario = LocalDateTime.now().plusDays(1);
        when(doseRepository.save(any(DoseEntity.class))).thenAnswer(inv -> inv.getArgument(0));
        DoseEntity dose = doseService.cadastrarDose(7L, "Medicamento A", horario);
        assertEquals(7L, dose.getPacienteId());
        assertEquals("Medicamento A", dose.getIdMedicamento());
        assertEquals(horario, dose.getHorarioProgramado());
        assertEquals(StatusDose.PENDENTE, dose.getStatus());
    }

    @Test
    void cadastrarDose_horarioPassado_deveRejeitar() {
        assertThrows(IllegalArgumentException.class, () -> doseService.cadastrarDose(7L, "A", LocalDateTime.now().minusMinutes(1)));
        verify(doseRepository, never()).save(any());
    }

    @Test
    void listarDoses_deveConsultarSomentePacienteSolicitado() {
        doseService.listarDoses(9L);
        verify(doseRepository).findByPacienteIdOrderByHorarioProgramadoAsc(eq(9L));
    }

    @Test
    void adiarDose_jaAdiada_deveRejeitarNovoAdiamento() {
        DoseEntity dose = new DoseEntity();
        dose.setId(1L);
        dose.setPacienteId(7L);
        dose.setStatus(StatusDose.ADIADA);
        when(doseRepository.findById(1L)).thenReturn(Optional.of(dose));
        assertThrows(IllegalStateException.class, () -> doseService.adiarDose(1L, 7L));
        verify(doseRepository, never()).save(any());
    }
}
