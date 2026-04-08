package com.pluribus.iwms.faq.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pluribus.iwms.faq.domain.Faq;

public interface FaqRepository extends JpaRepository<Faq, Long> {

    List<Faq> findAllByActiveTrueOrderByCreatedAtDesc();

    List<Faq> findAllByOrderByCreatedAtDesc();
}
