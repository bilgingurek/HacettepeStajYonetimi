package com.pluribus.iwms.company.integration.repository;

import com.pluribus.iwms.company.domain.enums.CompanyStatus;
import com.pluribus.iwms.company.repository.CompanyRepository;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Sql(scripts = "classpath:db/uc08_statistics_test_data.sql")
@Sql(scripts = "classpath:db/uc08_statistics_cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
@DisplayName("UC-08 CompanyRepository Integration Tests")
class CompanyRepositoryIntegrationTest {

    @Autowired private CompanyRepository companyRepository;
    @Autowired private InternshipRepository internshipRepository;

    @Test
    void findByStatusOrderByNameAsc_returnsOnlyApprovedCompaniesAlphabetically() {
        var companies = companyRepository.findByStatusOrderByNameAsc(CompanyStatus.APPROVED);

        assertThat(companies)
                .extracting("name")
                .containsExactly("ASELSAN Test", "BAYKAR Test");
    }

    @Test
    void findAllByOrderByNameAsc_returnsAllStatusesAlphabetically() {
        var companies = companyRepository.findAllByOrderByNameAsc();

        assertThat(companies)
                .extracting("name")
                .containsExactly("ASELSAN Test", "Archived Test", "BAYKAR Test");
    }

    @Test
    void existsByNameIgnoreCase_checksDuplicateNames() {
        Long aselsanId = companyRepository.findByStatusOrderByNameAsc(CompanyStatus.APPROVED).get(0).getId();

        assertThat(companyRepository.existsByNameIgnoreCase("aselsan test")).isTrue();
        assertThat(companyRepository.existsByNameIgnoreCase("unknown company")).isFalse();
        assertThat(companyRepository.existsByNameIgnoreCaseAndIdNot("aselsan test", aselsanId)).isFalse();
        assertThat(companyRepository.existsByNameIgnoreCaseAndIdNot("baykar test", aselsanId)).isTrue();
    }

    @Test
    void countByCompanyId_countsLinkedInternshipsForCompanyDashboardCards() {
        Map<Long, Long> counts = internshipRepository.countByCompanyId()
                .stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],
                        row -> ((Number) row[1]).longValue()
                ));

        Long aselsanId = companyRepository.findByStatusOrderByNameAsc(CompanyStatus.APPROVED).get(0).getId();
        Long baykarId = companyRepository.findByStatusOrderByNameAsc(CompanyStatus.APPROVED).get(1).getId();

        assertThat(counts).containsEntry(aselsanId, 3L);
        assertThat(counts).containsEntry(baykarId, 3L);
    }
}
