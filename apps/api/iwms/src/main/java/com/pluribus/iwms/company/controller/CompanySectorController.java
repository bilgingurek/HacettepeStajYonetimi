package com.pluribus.iwms.company.controller;

import com.pluribus.iwms.company.dto.CompanySectorDTO;
import com.pluribus.iwms.company.dto.CreateCompanySectorRequest;
import com.pluribus.iwms.company.dto.UpdateCompanySectorRequest;
import com.pluribus.iwms.company.service.CompanySectorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coordinator/company-sectors")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('COORDINATOR', 'ADMIN')")
public class CompanySectorController {

    private final CompanySectorService companySectorService;

    @GetMapping
    public ResponseEntity<List<CompanySectorDTO>> findActive() {
        return ResponseEntity.ok(companySectorService.findActive());
    }

    @GetMapping("/all")
    public ResponseEntity<List<CompanySectorDTO>> findAll() {
        return ResponseEntity.ok(companySectorService.findAll());
    }

    @PostMapping
    public ResponseEntity<CompanySectorDTO> create(@Valid @RequestBody CreateCompanySectorRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(companySectorService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CompanySectorDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCompanySectorRequest req) {
        return ResponseEntity.ok(companySectorService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> archive(@PathVariable Long id) {
        companySectorService.archive(id);
        return ResponseEntity.noContent().build();
    }
}
