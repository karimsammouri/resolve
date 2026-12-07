package com.karimsammouri.resolve.service;

import com.karimsammouri.resolve.entity.KnowledgeDocument;
import com.karimsammouri.resolve.exception.InvalidDocumentException;
import com.karimsammouri.resolve.repository.KnowledgeDocumentRepository;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class KnowledgeBaseService {
    private static final int TOP_K = 5;
    private static final double SIMILARITY_THRESHOLD = 0.5;

    private final VectorStore vectorStore;
    private final TokenTextSplitter textSplitter;

    private final KnowledgeDocumentRepository knowledgeDocumentRepo;

    public KnowledgeBaseService(VectorStore vectorStore, KnowledgeDocumentRepository knowledgeDocumentRepo) {
        this.vectorStore = vectorStore;
        this.textSplitter = TokenTextSplitter.builder().withChunkSize(500).build();
        this.knowledgeDocumentRepo = knowledgeDocumentRepo;
    }

    public void indexDocument(KnowledgeDocument knowledgeDocument) {
        Document document = new Document(
                knowledgeDocument.getContent(),
                Map.of("organizationId",
                        knowledgeDocument.getOrganization().getId(),
                        "documentId",
                        knowledgeDocument.getId(),
                        "filename",
                        knowledgeDocument.getFilename()));

        List<Document> chunks = textSplitter.split(document);

        if (chunks.isEmpty()) {
            throw new InvalidDocumentException("Document contains no indexable content");
        }

        vectorStore.add(chunks);
    }

    public void deleteDocument(Long documentId, Long organizationId) {
        vectorStore.delete("documentId == '" + documentId +
                "' && organizationId == '" + organizationId + "'");
    }

    public List<Document> retrieveRelevantChunks(Long organizationId, String query) {
        // Retrieve relevant chunks from Qdrant
        List<Document> chunks = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(TOP_K)
                        .similarityThreshold(SIMILARITY_THRESHOLD)
                        .filterExpression("organizationId == '" + organizationId + "'")
                        .build());

        if (chunks == null || chunks.isEmpty()) {
            return List.of();
        }

        // Collect distinct document IDs
        Set<Long> documentIds = chunks.stream()
                .map(this::extractDocumentId)
                .collect(Collectors.toSet());

        // Verify that the documents still exist in MySQL
        Set<Long> existingDocumentIds =
                new HashSet<>(knowledgeDocumentRepo.findExistingDocumentIds(organizationId, documentIds));

        return chunks.stream()
                .filter(chunk -> existingDocumentIds.contains(extractDocumentId(chunk)))
                .toList();
    }

    private Long extractDocumentId(Document chunk) {
        return Long.parseLong((String) chunk.getMetadata().get("documentId"));
    }
}
