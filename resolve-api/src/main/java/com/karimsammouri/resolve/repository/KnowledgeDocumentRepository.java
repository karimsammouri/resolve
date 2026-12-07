package com.karimsammouri.resolve.repository;

import com.karimsammouri.resolve.entity.KnowledgeDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument, Long> {
    @EntityGraph(attributePaths = "uploadedByUser")
    Page<KnowledgeDocument> findByOrganization_Id(Long organizationId, Pageable pageable);

    @EntityGraph(attributePaths = "uploadedByUser")
    Optional<KnowledgeDocument> findByIdAndOrganization_Id(Long documentId, Long organizationId);

    @Query("""
            SELECT d.id
            FROM KnowledgeDocument d
            WHERE d.organization.id = :organizationId
                    AND d.id IN :documentIds
            """)
    List<Long> findExistingDocumentIds(Long organizationId, Collection<Long> documentIds);
}
