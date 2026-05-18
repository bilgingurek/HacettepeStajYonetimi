package com.pluribus.iwms.company.service;

import com.pluribus.iwms.company.domain.CompanySector;
import com.pluribus.iwms.company.dto.CompanySectorDTO;
import com.pluribus.iwms.company.dto.CreateCompanySectorRequest;
import com.pluribus.iwms.company.dto.UpdateCompanySectorRequest;
import com.pluribus.iwms.company.exception.CompanySectorNotFoundException;
import com.pluribus.iwms.company.repository.CompanySectorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CompanySectorService {

    private final CompanySectorRepository companySectorRepository;

    @Transactional(readOnly = true)
    public List<CompanySectorDTO> findActive() {
        return companySectorRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CompanySectorDTO> findAll() {
        return companySectorRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional
    public CompanySectorDTO create(CreateCompanySectorRequest req) {
        String name = req.getName().trim();
        if (companySectorRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("sectorNameAlreadyExists");
        }

        CompanySector sector = CompanySector.builder()
                .name(name)
                .code(uniqueCodeFor(name))
                .active(true)
                .build();

        return toDTO(companySectorRepository.save(sector));
    }

    @Transactional
    public CompanySectorDTO update(Long id, UpdateCompanySectorRequest req) {
        CompanySector sector = companySectorRepository.findById(id)
                .orElseThrow(() -> new CompanySectorNotFoundException(id));

        if (req.getName() != null) {
            String name = req.getName().trim();
            if (name.isBlank()) {
                throw new IllegalArgumentException("sectorNameRequired");
            }
            if (companySectorRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
                throw new IllegalArgumentException("sectorNameAlreadyExists");
            }
            sector.setName(name);
        }

        if (req.getActive() != null) {
            sector.setActive(req.getActive());
        }

        return toDTO(companySectorRepository.save(sector));
    }

    @Transactional
    public void archive(Long id) {
        CompanySector sector = companySectorRepository.findById(id)
                .orElseThrow(() -> new CompanySectorNotFoundException(id));
        sector.setActive(false);
        companySectorRepository.save(sector);
    }

    private String uniqueCodeFor(String name) {
        String base = normalizeCode(name);
        String candidate = base;
        int suffix = 2;
        while (companySectorRepository.existsByCodeIgnoreCase(candidate)) {
            candidate = base + "_" + suffix;
            suffix++;
        }
        return candidate;
    }

    private String normalizeCode(String value) {
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('ı', 'i')
                .replace('İ', 'I')
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        return normalized.isBlank() ? "SECTOR" : normalized;
    }

    private CompanySectorDTO toDTO(CompanySector sector) {
        return new CompanySectorDTO(
                sector.getId(),
                sector.getCode(),
                sector.getName(),
                sector.isActive()
        );
    }
}
