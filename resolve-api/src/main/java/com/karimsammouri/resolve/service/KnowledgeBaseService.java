package com.karimsammouri.resolve.service;

import com.karimsammouri.resolve.entity.KnowledgeDocument;
import com.karimsammouri.resolve.exception.InvalidDocumentException;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class KnowledgeBaseService {
    private final VectorStore vectorStore;
    private final TokenTextSplitter textSplitter;

    public KnowledgeBaseService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
        this.textSplitter = TokenTextSplitter.builder().withChunkSize(500).build();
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

        for (int i = 0; i < chunks.size(); i++) {
            chunks.get(i).getMetadata().put("chunkIndex", i);
        }

        vectorStore.add(chunks);
    }

    public void deleteDocument(Long documentId, Long organizationId) {
        vectorStore.delete("documentId == '" + documentId +
                "' && organizationId == '" + organizationId + "'");
    }
}
