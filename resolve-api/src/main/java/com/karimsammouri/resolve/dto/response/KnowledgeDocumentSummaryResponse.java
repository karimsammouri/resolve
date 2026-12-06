package com.karimsammouri.resolve.dto.response;

import java.time.LocalDateTime;

public record KnowledgeDocumentSummaryResponse(
        Long id,
        String filename,
        Long uploadedById,
        String uploadedByName,
        LocalDateTime createdAt
) {}
