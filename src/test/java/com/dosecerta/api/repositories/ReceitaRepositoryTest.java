package com.dosecerta.api.repositories;

import com.dosecerta.api.models.ReceitaEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessException;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Valida o mapeamento JPA real de {@link ReceitaEntity} e a consulta derivada
 * {@code findByPacienteIdAndFixadaTrue} em H2 (em memória).
 */
@DataJpaTest
@Import(RepositoryTestConfig.class)
class ReceitaRepositoryTest {

    private static final LocalDateTime DATA_UPLOAD = LocalDateTime.of(2026, 11, 30, 14, 15, 0);

    @Autowired
    private ReceitaRepository receitaRepository;

    @Autowired
    private TestEntityManager entityManager;

    private ReceitaEntity criarReceita(Long pacienteId, String urlImagem, boolean fixada) {
        ReceitaEntity receita = new ReceitaEntity();
        receita.setPacienteId(pacienteId);
        receita.setUrlImagem(urlImagem);
        receita.setFixada(fixada);
        receita.setDataUpload(DATA_UPLOAD);
        return receita;
    }

    @Test
    void salvar_receita_devePersistirEDevolverTodosOsCampos() {
        ReceitaEntity salva = receitaRepository.save(criarReceita(1L, "uploads/receita.jpg", true));
        entityManager.flush();
        entityManager.clear();

        assertNotNull(salva.getId(), "O banco deve gerar o id (IDENTITY)");
        ReceitaEntity recuperada = receitaRepository.findById(salva.getId()).orElseThrow();

        assertEquals(Long.valueOf(1L), recuperada.getPacienteId());
        assertEquals("uploads/receita.jpg", recuperada.getUrlImagem());
        assertTrue(recuperada.isFixada());
        assertEquals(DATA_UPLOAD, recuperada.getDataUpload());
    }

    @Test
    void mapeamento_tabelaReceitas_deveTerExatamenteAsColunasEsperadas() {
        @SuppressWarnings("unchecked")
        List<Object> colunas = entityManager.getEntityManager()
                .createNativeQuery("select upper(column_name) from information_schema.columns "
                        + "where upper(table_name) = 'RECEITAS'")
                .getResultList();

        Set<String> nomes = new HashSet<>();
        colunas.forEach(coluna -> nomes.add(coluna.toString()));

        assertEquals(Set.of("ID", "PACIENTE_ID", "URL_IMAGEM", "IMAGEM", "TIPO_IMAGEM", "FIXADA", "DATA_UPLOAD"), nomes);
    }

    @Test
    void salvarReceita_devePersistirFotoEContentType() {
        byte[] foto = {0, 1, 2, 3};
        ReceitaEntity receita = criarReceita(1L, null, true);
        receita.setImagem(foto);
        receita.setTipoImagem("image/png");

        ReceitaEntity salva = receitaRepository.save(receita);
        entityManager.flush();
        entityManager.clear();

        ReceitaEntity recuperada = receitaRepository.findById(salva.getId()).orElseThrow();
        assertArrayEquals(foto, recuperada.getImagem());
        assertEquals("image/png", recuperada.getTipoImagem());
    }

    @Test
    void findByPacienteIdAndFixadaTrue_comReceitaFixada_deveRetornarAReceitaDoPaciente() {
        receitaRepository.save(criarReceita(1L, "uploads/fixada.png", true));
        entityManager.flush();
        entityManager.clear();

        Optional<ReceitaEntity> resultado = receitaRepository.findByPacienteIdAndFixadaTrue(1L);

        assertTrue(resultado.isPresent());
        assertEquals("uploads/fixada.png", resultado.get().getUrlImagem());
        assertTrue(resultado.get().isFixada());
    }

    @Test
    void findByPacienteIdAndFixadaTrue_semReceitaFixada_deveRetornarVazio() {
        receitaRepository.save(criarReceita(1L, "uploads/antiga.jpg", false));
        entityManager.flush();
        entityManager.clear();

        assertTrue(receitaRepository.findByPacienteIdAndFixadaTrue(1L).isEmpty());
    }

    @Test
    void findByPacienteIdAndFixadaTrue_comFixadaENaoFixada_deveIgnorarAsNaoFixadas() {
        receitaRepository.save(criarReceita(1L, "uploads/antiga.jpg", false));
        receitaRepository.save(criarReceita(1L, "uploads/atual.jpg", true));
        entityManager.flush();
        entityManager.clear();

        ReceitaEntity resultado = receitaRepository.findByPacienteIdAndFixadaTrue(1L).orElseThrow();

        assertEquals("uploads/atual.jpg", resultado.getUrlImagem());
    }

    @Test
    void findByPacienteIdAndFixadaTrue_deveIsolarPorPaciente() {
        receitaRepository.save(criarReceita(2L, "uploads/paciente2.jpg", true));
        entityManager.flush();
        entityManager.clear();

        assertTrue(receitaRepository.findByPacienteIdAndFixadaTrue(1L).isEmpty(),
                "Receita fixada de outro paciente não pode ser retornada");
        assertEquals("uploads/paciente2.jpg",
                receitaRepository.findByPacienteIdAndFixadaTrue(2L).orElseThrow().getUrlImagem());
    }

    @Test
    void desfixarAntigaEFixarNova_deveRetornarSomenteANovaComoFixada() {
        ReceitaEntity antiga = receitaRepository.save(criarReceita(1L, "uploads/antiga.jpg", true));
        entityManager.flush();
        entityManager.clear();

        ReceitaEntity antigaGerenciada = receitaRepository.findById(antiga.getId()).orElseThrow();
        antigaGerenciada.setFixada(false);
        receitaRepository.save(antigaGerenciada);
        receitaRepository.save(criarReceita(1L, "uploads/nova.png", true));
        entityManager.flush();
        entityManager.clear();

        ReceitaEntity fixada = receitaRepository.findByPacienteIdAndFixadaTrue(1L).orElseThrow();
        assertEquals("uploads/nova.png", fixada.getUrlImagem());
        assertFalse(receitaRepository.findById(antiga.getId()).orElseThrow().isFixada());
        assertEquals(2, receitaRepository.count());
    }

    @Test
    void findByPacienteIdAndFixadaTrue_comDuasFixadasDoMesmoPaciente_deveFalhar() {
        // Documenta o risco: o banco não impede duas receitas fixadas por paciente.
        // A invariante "uma única fixada" depende do ReceitaService desfixar a anterior.
        receitaRepository.save(criarReceita(1L, "uploads/a.jpg", true));
        receitaRepository.save(criarReceita(1L, "uploads/b.jpg", true));
        entityManager.flush();
        entityManager.clear();

        assertThrows(DataAccessException.class, () -> receitaRepository.findByPacienteIdAndFixadaTrue(1L));
    }
}
