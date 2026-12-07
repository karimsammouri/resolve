package com.karimsammouri.resolve.service;

import com.karimsammouri.resolve.dto.response.KnowledgeDocumentResponse;
import com.karimsammouri.resolve.dto.response.KnowledgeDocumentSummaryResponse;
import com.karimsammouri.resolve.entity.KnowledgeDocument;
import com.karimsammouri.resolve.entity.Organization;
import com.karimsammouri.resolve.entity.User;
import com.karimsammouri.resolve.exception.InvalidDocumentException;
import com.karimsammouri.resolve.exception.ResourceNotFoundException;
import com.karimsammouri.resolve.repository.KnowledgeDocumentRepository;
import com.karimsammouri.resolve.repository.OrganizationRepository;
import com.karimsammouri.resolve.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AgentDocumentService {
    private static final long MAX_FILE_SIZE = 1024 * 1024;
    private static final Logger log = LoggerFactory.getLogger(AgentDocumentService.class);

    private final KnowledgeBaseService knowledgeBaseService;

    private final KnowledgeDocumentRepository knowledgeDocumentRepo;
    private final OrganizationRepository organizationRepo;
    private final UserRepository userRepo;

    public AgentDocumentService(KnowledgeBaseService knowledgeBaseService,
                                KnowledgeDocumentRepository knowledgeDocumentRepo,
                                OrganizationRepository organizationRepo,
                                UserRepository userRepo) {
        this.knowledgeBaseService = knowledgeBaseService;
        this.knowledgeDocumentRepo = knowledgeDocumentRepo;
        this.organizationRepo = organizationRepo;
        this.userRepo = userRepo;
    }

    @Transactional
    public KnowledgeDocumentResponse uploadDocument(Long userId,
                                                    Long organizationId,
                                                    String uploaderName,
                                                    MultipartFile file) {
        // Validate file size
        if (file.isEmpty()) {
            throw new InvalidDocumentException("File is empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidDocumentException("File exceeds 1 MB limit");
        }

        // Validate filename
        String filename = file.getOriginalFilename();

        if (filename == null ||
                filename.isBlank() ||
                filename.length() > 255 ||
                filename.contains("/") ||
                filename.contains("\\")) {
            throw new InvalidDocumentException("Invalid filename");
        }

        // Validate file extension
        String lowerFilename = filename.toLowerCase(Locale.ROOT);

        if (!lowerFilename.endsWith(".txt") && !lowerFilename.endsWith(".md")) {
            throw new InvalidDocumentException("Only .txt and .md files are supported");
        }

        // Extract document content
        String content;

        try {
            content = new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read file", ex);
        }

        if (content.isBlank()) {
            throw new InvalidDocumentException("Document content is empty");
        }

        // Obtain entity references
        Organization organization = organizationRepo.getReferenceById(organizationId);

        User user = userRepo.getReferenceById(userId);

        // Create and save document
        KnowledgeDocument document = new KnowledgeDocument(filename, content, organization, user);

        knowledgeDocumentRepo.save(document);

        // Register compensating Qdrant cleanup on transaction rollback
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    try {
                        knowledgeBaseService.deleteDocument(document.getId(), organizationId);
                    } catch (Exception ex) {
                        log.error("Failed to clean up vectors for rolled-back document #{} in organization #{}",
                                document.getId(), organizationId, ex);
                    }
                }
            }
        });

        // Index document in Qdrant
        knowledgeBaseService.indexDocument(document);

        return new KnowledgeDocumentResponse(
                document.getId(),
                filename,
                content,
                userId,
                uploaderName,
                document.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public KnowledgeDocumentResponse viewDocument(Long documentId, Long organizationId) {
        KnowledgeDocument document =
                knowledgeDocumentRepo.findByIdAndOrganization_Id(documentId, organizationId)
                        .orElseThrow(() -> new ResourceNotFoundException("Document not found: #" + documentId));

        return new KnowledgeDocumentResponse(
                documentId,
                document.getFilename(),
                document.getContent(),
                document.getUploadedByUser().getId(),
                document.getUploadedByUser().getName(),
                document.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public Page<KnowledgeDocumentSummaryResponse> viewDocuments(Long organizationId, Pageable pageable) {
        Page<KnowledgeDocument> documents =
                knowledgeDocumentRepo.findByOrganization_Id(organizationId, pageable);

        return documents.map(document -> new KnowledgeDocumentSummaryResponse(
                document.getId(),
                document.getFilename(),
                document.getUploadedByUser().getId(),
                document.getUploadedByUser().getName(),
                document.getCreatedAt()));
    }

    @Transactional
    public void deleteDocument(Long documentId, Long organizationId) {
        KnowledgeDocument knowledgeDocument =
                knowledgeDocumentRepo.findByIdAndOrganization_Id(documentId, organizationId)
                        .orElseThrow(() -> new ResourceNotFoundException("Document not found: #" + documentId));

        // Delete document from MySQL
        knowledgeDocumentRepo.delete(knowledgeDocument);
        knowledgeDocumentRepo.flush();

        // Delete associated vectors from Qdrant
        knowledgeBaseService.deleteDocument(documentId, organizationId);
    }
}
