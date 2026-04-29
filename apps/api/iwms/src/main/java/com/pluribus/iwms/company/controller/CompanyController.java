package com.pluribus.iwms.company.controller;

import com.pluribus.iwms.company.dto.CompanyInternshipDTO;
import com.pluribus.iwms.company.dto.CompanyResponseDTO;
import com.pluribus.iwms.company.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coordinator/companies")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping
    public ResponseEntity<List<CompanyResponseDTO>> findAll() {
        return ResponseEntity.ok(companyService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompanyResponseDTO> findById(@PathVariable Long id) {
        return companyService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/internships")
    public ResponseEntity<List<CompanyInternshipDTO>> findInternships(@PathVariable Long id) {
        return ResponseEntity.ok(companyService.findInternshipsByCompanyId(id));
    }
}
