package com.pluribus.iwms.company.service;

import com.pluribus.iwms.company.domain.Company;
import com.pluribus.iwms.company.domain.enums.CompanyStatus;
import com.pluribus.iwms.company.dto.CompanyInternshipDTO;
import com.pluribus.iwms.company.dto.CompanyResponseDTO;
import com.pluribus.iwms.company.repository.CompanyRepository;
import com.pluribus.iwms.internship.repository.InternshipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final InternshipRepository internshipRepository;

    @Transactional(readOnly = true)
    public List<CompanyResponseDTO> findAll() {
        Map<Long, Long> counts = buildCountMap();
        return companyRepository.findByStatusOrderByNameAsc(CompanyStatus.APPROVED)
                .stream()
                .map(c -> toDTO(c, counts))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<CompanyResponseDTO> findById(Long id) {
        Map<Long, Long> counts = buildCountMap();
        return companyRepository.findById(id).map(c -> toDTO(c, counts));
    }

    @Transactional(readOnly = true)
    public List<CompanyInternshipDTO> findInternshipsByCompanyId(Long companyId) {
        return internshipRepository.findByCompanyId(companyId)
                .stream()
                .map(i -> new CompanyInternshipDTO(
                        i.getId(),
                        i.getStudent().getUser().getFirstName() + " " + i.getStudent().getUser().getLastName(),
                        i.getStudent().getStudentNumber(),
                        i.getCourseCode() != null ? i.getCourseCode().name() : null,
                        i.getCurrentStatus().name(),
                        i.getStartDate(),
                        i.getEndDate(),
                        i.getWorkingDays()
                ))
                .collect(Collectors.toList());
    }

    private Map<Long, Long> buildCountMap() {
        return internshipRepository.countByCompanyId()
                .stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],
                        row -> (Long) row[1]
                ));
    }

    private CompanyResponseDTO toDTO(Company company, Map<Long, Long> counts) {
        return new CompanyResponseDTO(
                company.getId(),
                company.getName(),
                company.getSector(),
                company.getDescription(),
                company.getWebsite(),
                company.getAddress(),
                company.getStatus().name(),
                counts.getOrDefault(company.getId(), 0L)
        );
    }
}
