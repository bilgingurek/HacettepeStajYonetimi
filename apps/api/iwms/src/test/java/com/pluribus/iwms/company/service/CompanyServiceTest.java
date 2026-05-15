package com.pluribus.iwms.company.service;

import com.pluribus.iwms.auth.domain.User;
import com.pluribus.iwms.company.domain.Company;
import com.pluribus.iwms.company.domain.enums.CompanyStatus;
import com.pluribus.iwms.company.dto.CompanyInternshipDTO;
import com.pluribus.iwms.company.dto.CompanyResponseDTO;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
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
}
