package com.pluribus.iwms.company.repository;

import com.pluribus.iwms.company.domain.Company;
import com.pluribus.iwms.company.domain.enums.CompanyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    List<Company> findByStatusOrderByNameAsc(CompanyStatus status);
    List<Company> findAllByOrderByNameAsc();
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
    boolean existsByNameIgnoreCase(String name);
}
