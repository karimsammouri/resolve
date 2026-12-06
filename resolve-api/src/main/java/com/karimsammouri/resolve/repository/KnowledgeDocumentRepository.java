package com.karimsammouri.resolve.repository;

import com.karimsammouri.resolve.entity.KnowledgeDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument, Long> {
    @EntityGraph(attributePaths = "uploadedByUser")
    Page<KnowledgeDocument> findByOrganization_Id(Long organizationId, Pageable pageable);

    @EntityGraph(attributePaths = "uploadedByUser")
    Optional<KnowledgeDocument> findByIdAndOrganization_Id(Long documentId, Long organizationId);
}
