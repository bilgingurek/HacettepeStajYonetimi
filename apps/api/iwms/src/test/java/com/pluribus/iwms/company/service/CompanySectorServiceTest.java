package com.pluribus.iwms.company.service;

import com.pluribus.iwms.company.domain.CompanySector;
import com.pluribus.iwms.company.dto.CompanySectorDTO;
import com.pluribus.iwms.company.dto.CreateCompanySectorRequest;
import com.pluribus.iwms.company.dto.UpdateCompanySectorRequest;
import com.pluribus.iwms.company.exception.CompanySectorNotFoundException;
import com.pluribus.iwms.company.repository.CompanySectorRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CompanySectorService Unit Tests")
class CompanySectorServiceTest {

    @Mock private CompanySectorRepository companySectorRepository;

    @InjectMocks
    private CompanySectorService companySectorService;

    @Test
    void findActive_returnsOnlyActiveSectorsAsDtos() {
        CompanySector defense = sector(1L, "DEFENSE", "Defense", true);
        CompanySector software = sector(2L, "SOFTWARE", "Software", true);

        when(companySectorRepository.findByActiveTrueOrderByNameAsc()).thenReturn(List.of(defense, software));

        List<CompanySectorDTO> response = companySectorService.findActive();

        assertThat(response).hasSize(2);
        assertThat(response).extracting(CompanySectorDTO::code)
                .containsExactly("DEFENSE", "SOFTWARE");
        assertThat(response).extracting(CompanySectorDTO::active)
                .containsOnly(true);
    }

    @Test
    void findAll_returnsSectorsAcrossStatusesAsDtos() {
        CompanySector archived = sector(1L, "ARCHIVED", "Archived", false);
        CompanySector software = sector(2L, "SOFTWARE", "Software", true);

        when(companySectorRepository.findAllByOrderByNameAsc()).thenReturn(List.of(archived, software));

        List<CompanySectorDTO> response = companySectorService.findAll();

        assertThat(response).hasSize(2);
        assertThat(response).extracting(CompanySectorDTO::active)
                .containsExactly(false, true);
    }

    @Test
    void create_trimsNameNormalizesCodeAndDefaultsActive() {
        CreateCompanySectorRequest request = createRequest("  Advanced Analytics  ");

        when(companySectorRepository.existsByNameIgnoreCase("Advanced Analytics")).thenReturn(false);
        when(companySectorRepository.existsByCodeIgnoreCase("ADVANCED_ANALYTICS")).thenReturn(false);
        when(companySectorRepository.save(any(CompanySector.class))).thenAnswer(invocation -> {
            CompanySector saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        CompanySectorDTO response = companySectorService.create(request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.name()).isEqualTo("Advanced Analytics");
        assertThat(response.code()).isEqualTo("ADVANCED_ANALYTICS");
        assertThat(response.active()).isTrue();
    }

    @Test
    void create_appendsSuffixWhenNormalizedCodeAlreadyExists() {
        CreateCompanySectorRequest request = createRequest("Data Science");

        when(companySectorRepository.existsByNameIgnoreCase("Data Science")).thenReturn(false);
        when(companySectorRepository.existsByCodeIgnoreCase("DATA_SCIENCE")).thenReturn(true);
        when(companySectorRepository.existsByCodeIgnoreCase("DATA_SCIENCE_2")).thenReturn(false);
        when(companySectorRepository.save(any(CompanySector.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CompanySectorDTO response = companySectorService.create(request);

        assertThat(response.code()).isEqualTo("DATA_SCIENCE_2");
        assertThat(response.name()).isEqualTo("Data Science");
    }

    @Test
    void create_rejectsDuplicateNameAfterTrim() {
        CreateCompanySectorRequest request = createRequest(" Software ");
        when(companySectorRepository.existsByNameIgnoreCase("Software")).thenReturn(true);

        assertThatThrownBy(() -> companySectorService.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("sectorNameAlreadyExists");
    }

    @Test
    void update_updatesProvidedNameAndActiveFlag() {
        CompanySector sector = sector(5L, "SOFTWARE", "Software", true);
        UpdateCompanySectorRequest request = updateRequest(" Cloud Platforms ", false);

        when(companySectorRepository.findById(5L)).thenReturn(Optional.of(sector));
        when(companySectorRepository.existsByNameIgnoreCaseAndIdNot("Cloud Platforms", 5L)).thenReturn(false);
        when(companySectorRepository.save(sector)).thenReturn(sector);

        CompanySectorDTO response = companySectorService.update(5L, request);

        assertThat(response.code()).isEqualTo("SOFTWARE");
        assertThat(response.name()).isEqualTo("Cloud Platforms");
        assertThat(response.active()).isFalse();
    }

    @Test
    void update_rejectsBlankNameAfterTrim() {
        CompanySector sector = sector(5L, "SOFTWARE", "Software", true);
        UpdateCompanySectorRequest request = updateRequest("   ", null);

        when(companySectorRepository.findById(5L)).thenReturn(Optional.of(sector));

        assertThatThrownBy(() -> companySectorService.update(5L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("sectorNameRequired");
    }

    @Test
    void update_rejectsDuplicateNameOnAnotherSector() {
        CompanySector sector = sector(5L, "SOFTWARE", "Software", true);
        UpdateCompanySectorRequest request = updateRequest("Defense", null);

        when(companySectorRepository.findById(5L)).thenReturn(Optional.of(sector));
        when(companySectorRepository.existsByNameIgnoreCaseAndIdNot("Defense", 5L)).thenReturn(true);

        assertThatThrownBy(() -> companySectorService.update(5L, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("sectorNameAlreadyExists");
    }

    @Test
    void update_unknownSectorThrowsNotFound() {
        when(companySectorRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> companySectorService.update(404L, updateRequest("Cloud", null)))
                .isInstanceOf(CompanySectorNotFoundException.class)
                .hasMessage("companySectorNotFound:404");
    }

    @Test
    void archive_setsSectorInactive() {
        CompanySector sector = sector(5L, "SOFTWARE", "Software", true);

        when(companySectorRepository.findById(5L)).thenReturn(Optional.of(sector));
        when(companySectorRepository.save(sector)).thenReturn(sector);

        companySectorService.archive(5L);

        assertThat(sector.isActive()).isFalse();
        verify(companySectorRepository).save(sector);
    }

    @Test
    void archive_unknownSectorThrowsNotFound() {
        when(companySectorRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> companySectorService.archive(404L))
                .isInstanceOf(CompanySectorNotFoundException.class)
                .hasMessage("companySectorNotFound:404");
    }

    private static CompanySector sector(Long id, String code, String name, boolean active) {
        return CompanySector.builder()
                .id(id)
                .code(code)
                .name(name)
                .active(active)
                .build();
    }

    private static CreateCompanySectorRequest createRequest(String name) {
        CreateCompanySectorRequest request = new CreateCompanySectorRequest();
        ReflectionTestUtils.setField(request, "name", name);
        return request;
    }

    private static UpdateCompanySectorRequest updateRequest(String name, Boolean active) {
        UpdateCompanySectorRequest request = new UpdateCompanySectorRequest();
        ReflectionTestUtils.setField(request, "name", name);
        ReflectionTestUtils.setField(request, "active", active);
        return request;
    }
}
