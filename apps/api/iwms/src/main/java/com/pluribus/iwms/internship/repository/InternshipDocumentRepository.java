package com.pluribus.iwms.internship.repository;

import com.pluribus.iwms.internship.domain.InternshipDocument;
import com.pluribus.iwms.internship.domain.enums.InternshipDocumentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InternshipDocumentRepository extends JpaRepository<InternshipDocument, Long> {
    Optional<InternshipDocument> findByInternshipIdAndDocumentType(Long internshipId, InternshipDocumentType documentType);

    List<InternshipDocument> findByInternshipId(Long internshipId);
}

