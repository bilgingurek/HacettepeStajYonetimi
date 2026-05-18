package com.pluribus.iwms.company.service;

import com.pluribus.iwms.company.domain.Company;
import com.pluribus.iwms.company.domain.enums.CompanyStatus;
import com.pluribus.iwms.company.dto.ChangeStatusRequest;
import com.pluribus.iwms.company.dto.CompanyInternshipDTO;
import com.pluribus.iwms.company.dto.CompanyResponseDTO;
import com.pluribus.iwms.company.dto.CreateCompanyRequest;
import com.pluribus.iwms.company.dto.UpdateCompanyRequest;
import com.pluribus.iwms.company.exception.CompanyNotFoundException;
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
    public List<CompanyResponseDTO> findAllForAdmin() {
        Map<Long, Long> counts = buildCountMap();
        return companyRepository.findAllByOrderByNameAsc()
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

    @Transactional
    public CompanyResponseDTO createCompany(CreateCompanyRequest req) {
        String name = req.getName().trim();
        if (companyRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("companyNameAlreadyExists");
        }
        Company company = Company.builder()
                .name(name)
                .sector(normalizeOptional(req.getSector()))
                .description(normalizeOptional(req.getDescription()))
                .website(normalizeOptional(req.getWebsite()))
                .address(normalizeOptional(req.getAddress()))
                .status(CompanyStatus.APPROVED)
                .build();
        company = companyRepository.save(company);
        return toDTO(company, buildCountMap());
    }

    @Transactional
    public CompanyResponseDTO updateCompany(Long id, UpdateCompanyRequest req) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new CompanyNotFoundException(id));

        if (req.getName() != null) {
            String name = req.getName().trim();
            if (name.isBlank()) {
                throw new IllegalArgumentException("companyNameRequired");
            }
            if (companyRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                throw new IllegalArgumentException("companyNameAlreadyExists");
            }
            company.setName(name);
        }
        if (req.getSector() != null) company.setSector(normalizeOptional(req.getSector()));
        if (req.getDescription() != null) company.setDescription(normalizeOptional(req.getDescription()));
        if (req.getWebsite() != null) company.setWebsite(normalizeOptional(req.getWebsite()));
        if (req.getAddress() != null) company.setAddress(normalizeOptional(req.getAddress()));

        company = companyRepository.save(company);
        return toDTO(company, buildCountMap());
    }

    @Transactional
    public CompanyResponseDTO changeStatus(Long id, ChangeStatusRequest req) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new CompanyNotFoundException(id));
        company.setStatus(req.getNewStatus());
        company = companyRepository.save(company);
        return toDTO(company, buildCountMap());
    }

    @Transactional
    public void archiveCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new CompanyNotFoundException(id));
        company.setStatus(CompanyStatus.ARCHIVED);
        companyRepository.save(company);
    }

    @Transactional
    public void deleteCompany(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new CompanyNotFoundException(id));
        if (internshipRepository.existsByCompanyId(id)) {
            throw new IllegalStateException("companyHasInternships");
        }
        companyRepository.delete(company);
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

    private String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isBlank() ? null : trimmed;
    }
}
