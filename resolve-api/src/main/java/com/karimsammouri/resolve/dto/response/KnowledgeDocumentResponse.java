package com.karimsammouri.resolve.dto.response;

import java.time.LocalDateTime;

public record KnowledgeDocumentResponse(
        Long id,
        String filename,
        String content,
        Long uploadedById,
        String uploadedByName,
        LocalDateTime createdAt
) {}
