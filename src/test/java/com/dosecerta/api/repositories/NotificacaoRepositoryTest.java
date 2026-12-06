package com.dosecerta.api.repositories;

import com.dosecerta.api.models.NotificacaoEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Valida o mapeamento JPA real de {@link NotificacaoEntity} em H2 (em memória).
 * Após cada gravação é feito flush + clear para que a leitura venha do banco e não do cache de 1º nível.
 */
@DataJpaTest
@Import(RepositoryTestConfig.class)
class NotificacaoRepositoryTest {

    private static final LocalDateTime HORARIO = LocalDateTime.of(2026, 12, 10, 8, 30, 0);
    private static final String MENSAGEM_PRIVADA = "Hora da sua medicacao - DoseCerta";

    @Autowired
    private NotificacaoRepository notificacaoRepository;

    @Autowired
    private TestEntityManager entityManager;

    private NotificacaoEntity criarNotificacao(Long pacienteId, String mensagem, boolean ocultarNome) {
        NotificacaoEntity notificacao = new NotificacaoEntity();
        notificacao.setPacienteId(pacienteId);
        notificacao.setHorarioAgendado(HORARIO);
        notificacao.setMensagemTelaBloqueio(mensagem);
        notificacao.setOcultarNome(ocultarNome);
        return notificacao;
    }

    @Test
    void salvar_notificacaoComPrivacidade_devePersistirEDevolverTodosOsCampos() {
        NotificacaoEntity salva = notificacaoRepository.save(criarNotificacao(1L, MENSAGEM_PRIVADA, true));
        entityManager.flush();
        entityManager.clear();

        assertNotNull(salva.getId(), "O banco deve gerar o id (IDENTITY)");
        Optional<NotificacaoEntity> recuperada = notificacaoRepository.findById(salva.getId());

        assertTrue(recuperada.isPresent());
        assertEquals(Long.valueOf(1L), recuperada.get().getPacienteId());
        assertEquals(HORARIO, recuperada.get().getHorarioAgendado());
        assertEquals(MENSAGEM_PRIVADA, recuperada.get().getMensagemTelaBloqueio());
        assertTrue(recuperada.get().isOcultarNome());
    }

    @Test
    void salvar_notificacaoSemPrivacidade_devePersistirOcultarNomeFalseEMensagemComMedicamento() {
        String mensagem = "Hora de tomar: Losartana 50mg";
        NotificacaoEntity salva = notificacaoRepository.save(criarNotificacao(2L, mensagem, false));
        entityManager.flush();
        entityManager.clear();

        NotificacaoEntity recuperada = notificacaoRepository.findById(salva.getId()).orElseThrow();

        assertFalse(recuperada.isOcultarNome());
        assertEquals(mensagem, recuperada.getMensagemTelaBloqueio());
        assertEquals(Long.valueOf(2L), recuperada.getPacienteId());
    }

    @Test
    void salvar_duasNotificacoes_deveGerarIdsDistintosEListarAmbas() {
        NotificacaoEntity primeira = notificacaoRepository.save(criarNotificacao(1L, MENSAGEM_PRIVADA, true));
        NotificacaoEntity segunda = notificacaoRepository.save(criarNotificacao(1L, MENSAGEM_PRIVADA, true));
        entityManager.flush();
        entityManager.clear();

        assertNotEquals(primeira.getId(), segunda.getId());
        assertEquals(2, notificacaoRepository.findAll().size());
    }

    @Test
    void remover_notificacaoExistente_naoDeveMaisSerEncontrada() {
        NotificacaoEntity salva = notificacaoRepository.save(criarNotificacao(1L, MENSAGEM_PRIVADA, true));
        entityManager.flush();

        notificacaoRepository.deleteById(salva.getId());
        entityManager.flush();
        entityManager.clear();

        assertFalse(notificacaoRepository.existsById(salva.getId()));
        assertEquals(0, notificacaoRepository.count());
    }

    @Test
    void mapeamento_tabelaNotificacoes_deveTerExatamenteAsColunasEsperadas() {
        @SuppressWarnings("unchecked")
        List<Object> colunas = entityManager.getEntityManager()
                .createNativeQuery("select upper(column_name) from information_schema.columns "
                        + "where upper(table_name) = 'NOTIFICACOES'")
                .getResultList();

        Set<String> nomes = new HashSet<>();
        colunas.forEach(coluna -> nomes.add(coluna.toString()));

        assertEquals(
                Set.of("ID", "PACIENTE_ID", "HORARIO_AGENDADO", "MENSAGEM_TELA_BLOQUEIO",
                        "NOME_MEDICAMENTO", "OCULTAR_NOME", "NOTIFICADA"),
                nomes,
                "A tabela notificacoes deve persistir o medicamento e o estado do lembrete, além da mensagem da tela de bloqueio");
    }
}
