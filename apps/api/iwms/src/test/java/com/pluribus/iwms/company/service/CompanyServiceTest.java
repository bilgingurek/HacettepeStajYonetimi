package com.pluribus.iwms.company.service;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.company.domain.Company;
import com.pluribus.iwms.company.domain.enums.CompanyStatus;
import com.pluribus.iwms.company.dto.ChangeStatusRequest;
import com.pluribus.iwms.company.dto.CompanyInternshipDTO;
import com.pluribus.iwms.company.dto.CompanyResponseDTO;
import com.pluribus.iwms.company.dto.CreateCompanyRequest;
import com.pluribus.iwms.company.dto.UpdateCompanyRequest;
import com.pluribus.iwms.company.exception.CompanyNotFoundException;
import com.pluribus.iwms.company.repository.CompanyRepository;
import com.pluribus.iwms.internship.domain.Internship;
import com.pluribus.iwms.internship.domain.enums.CourseCode;
import com.pluribus.iwms.internship.domain.enums.InternshipStatus;
import com.pluribus.iwms.internship.domain.enums.InternshipType;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import com.pluribus.iwms.student.domain.StudentProfile;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CompanyService Unit Tests")
class CompanyServiceTest {

    @Mock private CompanyRepository companyRepository;
    @Mock private InternshipRepository internshipRepository;

    @InjectMocks
    private CompanyService companyService;

    @Test
    void findAll_returnsApprovedCompaniesWithInternshipCounts() {
        Company aselsan = company(1L, "ASELSAN Test", CompanyStatus.APPROVED);
        Company baykar = company(2L, "BAYKAR Test", CompanyStatus.APPROVED);

        when(internshipRepository.countByCompanyId()).thenReturn(rows(row(1L, 3L)));
        when(companyRepository.findByStatusOrderByNameAsc(CompanyStatus.APPROVED)).thenReturn(List.of(aselsan, baykar));

        List<CompanyResponseDTO> response = companyService.findAll();

        assertThat(response).hasSize(2);
        assertThat(response.get(0).name()).isEqualTo("ASELSAN Test");
        assertThat(response.get(0).internshipCount()).isEqualTo(3);
        assertThat(response.get(1).internshipCount()).isZero();
    }

    @Test
    void findById_returnsCompanyEvenWhenArchivedWithCount() {
        Company archived = company(3L, "Archived Test", CompanyStatus.ARCHIVED);

        when(internshipRepository.countByCompanyId()).thenReturn(rows(row(3L, 1L)));
        when(companyRepository.findById(3L)).thenReturn(Optional.of(archived));

        Optional<CompanyResponseDTO> response = companyService.findById(3L);

        assertThat(response).isPresent();
        assertThat(response.get().status()).isEqualTo("ARCHIVED");
        assertThat(response.get().internshipCount()).isEqualTo(1);
    }

    @Test
    void findById_returnsEmptyWhenCompanyDoesNotExist() {
        when(internshipRepository.countByCompanyId()).thenReturn(List.of());
        when(companyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(companyService.findById(99L)).isEmpty();
    }

    @Test
    void findAllForAdmin_returnsCompaniesAcrossStatuses() {
        Company approved = company(1L, "ASELSAN Test", CompanyStatus.APPROVED);
        Company archived = company(3L, "Archived Test", CompanyStatus.ARCHIVED);

        when(internshipRepository.countByCompanyId()).thenReturn(rows(row(3L, 1L)));
        when(companyRepository.findAllByOrderByNameAsc()).thenReturn(List.of(approved, archived));

        List<CompanyResponseDTO> response = companyService.findAllForAdmin();

        assertThat(response).hasSize(2);
        assertThat(response).extracting(CompanyResponseDTO::status)
                .containsExactly("APPROVED", "ARCHIVED");
        assertThat(response.get(1).internshipCount()).isEqualTo(1);
    }

    @Test
    void createCompany_trimsNameNormalizesOptionalFieldsAndDefaultsApproved() {
        CreateCompanyRequest request = createRequest("  Pluribus Tech  ");
        ReflectionTestUtils.setField(request, "sector", "  SOFTWARE  ");
        ReflectionTestUtils.setField(request, "description", " ");
        ReflectionTestUtils.setField(request, "website", " https://pluribus.example ");

        when(companyRepository.existsByNameIgnoreCase("Pluribus Tech")).thenReturn(false);
        when(companyRepository.save(any(Company.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(internshipRepository.countByCompanyId()).thenReturn(List.of());

        CompanyResponseDTO response = companyService.createCompany(request);

        assertThat(response.name()).isEqualTo("Pluribus Tech");
        assertThat(response.sector()).isEqualTo("SOFTWARE");
        assertThat(response.description()).isNull();
        assertThat(response.website()).isEqualTo("https://pluribus.example");
        assertThat(response.status()).isEqualTo("APPROVED");
    }

    @Test
    void createCompany_rejectsDuplicateNameAfterTrim() {
        CreateCompanyRequest request = createRequest(" ASELSAN Test ");
        when(companyRepository.existsByNameIgnoreCase("ASELSAN Test")).thenReturn(true);

        assertThatThrownBy(() -> companyService.createCompany(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("companyNameAlreadyExists");
    }

    @Test
    void updateCompany_updatesProvidedFieldsAndClearsBlankOptionalFields() {
        Company company = company(1L, "Old Name", CompanyStatus.APPROVED);
        UpdateCompanyRequest request = updateRequest(" New Name ");
        ReflectionTestUtils.setField(request, "sector", " ");
        ReflectionTestUtils.setField(request, "description", " New description ");

        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(companyRepository.existsByNameIgnoreCaseAndIdNot("New Name", 1L)).thenReturn(false);
        when(companyRepository.save(company)).thenReturn(company);
        when(internshipRepository.countByCompanyId()).thenReturn(List.of());

        CompanyResponseDTO response = companyService.updateCompany(1L, request);

        assertThat(response.name()).isEqualTo("New Name");
        assertThat(response.sector()).isNull();
        assertThat(response.description()).isEqualTo("New description");
    }

    @Test
    void updateCompany_unknownCompanyThrowsNotFound() {
        when(companyRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> companyService.updateCompany(404L, updateRequest("Name")))
                .isInstanceOf(CompanyNotFoundException.class)
                .hasMessage("companyNotFound:404");
    }

    @Test
    void changeStatus_updatesCompanyStatus() {
        Company company = company(1L, "ASELSAN Test", CompanyStatus.APPROVED);
        ChangeStatusRequest request = statusRequest(CompanyStatus.SUSPENDED);

        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(companyRepository.save(company)).thenReturn(company);
        when(internshipRepository.countByCompanyId()).thenReturn(List.of());

        CompanyResponseDTO response = companyService.changeStatus(1L, request);

        assertThat(response.status()).isEqualTo("SUSPENDED");
    }

    @Test
    void archiveCompany_setsStatusToArchived() {
        Company company = company(1L, "ASELSAN Test", CompanyStatus.APPROVED);

        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(companyRepository.save(company)).thenReturn(company);

        companyService.archiveCompany(1L);

        assertThat(company.getStatus()).isEqualTo(CompanyStatus.ARCHIVED);
    }

    @Test
    void deleteCompany_removesCompanyWithoutInternships() {
        Company company = company(1L, "Delete Me Ltd", CompanyStatus.APPROVED);

        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(internshipRepository.findByCompanyId(1L)).thenReturn(List.of());

        companyService.deleteCompany(1L);

        verify(companyRepository).delete(company);
    }

    @Test
    void deleteCompany_rejectsCompanyWithInternships() {
        Company company = company(1L, "ASELSAN Test", CompanyStatus.APPROVED);
        Internship internship = Internship.builder().id(10L).companyId(1L).build();

        when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
        when(internshipRepository.findByCompanyId(1L)).thenReturn(List.of(internship));

        assertThatThrownBy(() -> companyService.deleteCompany(1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("companyHasInternships");
    }

    @Test
    void findInternshipsByCompanyId_mapsStudentAndInternshipFields() {
        Internship internship = Internship.builder()
                .id(10L)
                .student(student("Ada", "Zeka", "22000002"))
                .internshipType(InternshipType.MANDATORY)
                .courseCode(CourseCode.BBM425)
                .currentStatus(InternshipStatus.APPROVED)
                .startDate(LocalDate.of(2025, 9, 1))
                .endDate(LocalDate.of(2025, 11, 14))
                .workingDays(50)
                .build();

        when(internshipRepository.findByCompanyId(2L)).thenReturn(List.of(internship));

        List<CompanyInternshipDTO> response = companyService.findInternshipsByCompanyId(2L);

        assertThat(response).hasSize(1);
        assertThat(response.get(0).studentName()).isEqualTo("Ada Zeka");
        assertThat(response.get(0).studentNumber()).isEqualTo("22000002");
        assertThat(response.get(0).courseCode()).isEqualTo("BBM425");
        assertThat(response.get(0).status()).isEqualTo("APPROVED");
        assertThat(response.get(0).workingDays()).isEqualTo(50);
    }

    private static Company company(Long id, String name, CompanyStatus status) {
        return Company.builder()
                .id(id)
                .name(name)
                .sector("TECHNOLOGY")
                .description("Description")
                .website("https://example.test")
                .address("Ankara")
                .status(status)
                .build();
    }

    private static StudentProfile student(String firstName, String lastName, String studentNumber) {
        return StudentProfile.builder()
                .user(User.builder().firstName(firstName).lastName(lastName).build())
                .studentNumber(studentNumber)
                .department("Artificial Intelligence Engineering")
                .classYear(3)
                .build();
    }

    private static Object[] row(Long companyId, Long count) {
        return new Object[] { companyId, count };
    }

    private static List<Object[]> rows(Object[]... rows) {
        return List.of(rows);
    }

    private static CreateCompanyRequest createRequest(String name) {
        CreateCompanyRequest request = new CreateCompanyRequest();
        ReflectionTestUtils.setField(request, "name", name);
        return request;
    }

    private static UpdateCompanyRequest updateRequest(String name) {
        UpdateCompanyRequest request = new UpdateCompanyRequest();
        ReflectionTestUtils.setField(request, "name", name);
        return request;
    }

    private static ChangeStatusRequest statusRequest(CompanyStatus status) {
        ChangeStatusRequest request = new ChangeStatusRequest();
        ReflectionTestUtils.setField(request, "newStatus", status);
        return request;
    }
}
