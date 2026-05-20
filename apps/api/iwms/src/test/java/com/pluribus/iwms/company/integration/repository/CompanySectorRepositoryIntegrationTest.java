package com.pluribus.iwms.company.integration.repository;

import com.pluribus.iwms.company.domain.CompanySector;
import com.pluribus.iwms.company.repository.CompanySectorRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("CompanySectorRepository Integration Tests")
class CompanySectorRepositoryIntegrationTest {

    @Autowired private CompanySectorRepository companySectorRepository;

    @Test
    void findByActiveTrueOrderByNameAsc_returnsOnlyActiveSectorsAlphabetically() {
        companySectorRepository.save(sector("SOFTWARE", "Software", true));
        companySectorRepository.save(sector("DEFENSE", "Defense", true));
        companySectorRepository.save(sector("ARCHIVED", "Archived", false));

        var sectors = companySectorRepository.findByActiveTrueOrderByNameAsc();

        assertThat(sectors)
                .extracting(CompanySector::getName)
                .containsExactly("Defense", "Software");
    }

    @Test
    void findAllByOrderByNameAsc_returnsAllSectorsAlphabetically() {
        companySectorRepository.save(sector("SOFTWARE", "Software", true));
        companySectorRepository.save(sector("DEFENSE", "Defense", true));
        companySectorRepository.save(sector("ARCHIVED", "Archived", false));

        var sectors = companySectorRepository.findAllByOrderByNameAsc();

        assertThat(sectors)
                .extracting(CompanySector::getName)
                .containsExactly("Archived", "Defense", "Software");
    }

    @Test
    void existsMethods_matchCodeAndNameCaseInsensitively() {
        CompanySector software = companySectorRepository.saveAndFlush(sector("SOFTWARE", "Software", true));
        companySectorRepository.saveAndFlush(sector("DEFENSE", "Defense", true));

        assertThat(companySectorRepository.existsByCodeIgnoreCase("software")).isTrue();
        assertThat(companySectorRepository.existsByCodeIgnoreCase("unknown")).isFalse();
        assertThat(companySectorRepository.existsByNameIgnoreCase("software")).isTrue();
        assertThat(companySectorRepository.existsByNameIgnoreCase("unknown")).isFalse();
        assertThat(companySectorRepository.existsByNameIgnoreCaseAndIdNot("software", software.getId())).isFalse();
        assertThat(companySectorRepository.existsByNameIgnoreCaseAndIdNot("defense", software.getId())).isTrue();
    }

    private static CompanySector sector(String code, String name, boolean active) {
        return CompanySector.builder()
                .code(code)
                .name(name)
                .active(active)
                .build();
    }
}
