package com.pluribus.iwms.company.repository;

import com.pluribus.iwms.company.domain.CompanySector;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompanySectorRepository extends JpaRepository<CompanySector, Long> {

    List<CompanySector> findByActiveTrueOrderByNameAsc();

    List<CompanySector> findAllByOrderByNameAsc();

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
