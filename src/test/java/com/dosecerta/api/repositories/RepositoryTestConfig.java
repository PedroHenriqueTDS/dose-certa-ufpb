package com.dosecerta.api.repositories;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Configuração dos slices {@code @DataJpaTest} da Sprint 6.
 *
 * <p>Registra apenas os repositórios da Sprint 6 (Notificacao e Receita). O
 * {@link UsuarioRepository} (Sprint 5) estende {@code Repository<Object, Long>} e declara um
 * método que o Spring Data não consegue derivar, o que impede a criação do contexto JPA caso
 * ele seja escaneado; {@link DoseRepository} fica fora por não fazer parte do escopo destes testes.</p>
 */
@TestConfiguration
@EnableJpaRepositories(
        basePackageClasses = NotificacaoRepository.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = {UsuarioRepository.class, DoseRepository.class}))
public class RepositoryTestConfig {
}
