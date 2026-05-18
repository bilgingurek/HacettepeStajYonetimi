package com.pluribus.iwms.company.controller;

import com.pluribus.iwms.company.dto.ChangeStatusRequest;
import com.pluribus.iwms.company.dto.CompanyInternshipDTO;
import com.pluribus.iwms.company.dto.CompanyResponseDTO;
import com.pluribus.iwms.company.dto.CreateCompanyRequest;
import com.pluribus.iwms.company.dto.UpdateCompanyRequest;
import com.pluribus.iwms.company.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

    @GetMapping("/all")
    public ResponseEntity<List<CompanyResponseDTO>> findAllForAdmin() {
        return ResponseEntity.ok(companyService.findAllForAdmin());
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

    @PostMapping
    public ResponseEntity<CompanyResponseDTO> create(@Valid @RequestBody CreateCompanyRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(companyService.createCompany(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CompanyResponseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCompanyRequest req) {
        return ResponseEntity.ok(companyService.updateCompany(id, req));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<CompanyResponseDTO> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeStatusRequest req) {
        return ResponseEntity.ok(companyService.changeStatus(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archive(@PathVariable Long id) {
        companyService.archiveCompany(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/hard")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        companyService.deleteCompany(id);
        return ResponseEntity.noContent().build();
    }
}
