package com.karimsammouri.resolve.controller;

import com.karimsammouri.resolve.dto.response.KnowledgeDocumentResponse;
import com.karimsammouri.resolve.dto.response.KnowledgeDocumentSummaryResponse;
import com.karimsammouri.resolve.security.ResolveUserDetails;
import com.karimsammouri.resolve.service.AgentDocumentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/agent")
public class AgentDocumentController {
    private final AgentDocumentService agentDocumentService;

    public AgentDocumentController(AgentDocumentService agentDocumentService) {
        this.agentDocumentService = agentDocumentService;
    }

    @PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public KnowledgeDocumentSummaryResponse uploadDocument(@RequestParam MultipartFile file,
                                                           @AuthenticationPrincipal ResolveUserDetails principal) {
        return agentDocumentService.uploadDocument(
                principal.getId(),
                principal.getOrganizationId(),
                principal.getName(),
                file);
    }

    @GetMapping("/documents/{documentId}")
    public KnowledgeDocumentResponse viewDocument(@PathVariable Long documentId,
                                                  @AuthenticationPrincipal ResolveUserDetails principal) {
        return agentDocumentService.viewDocument(documentId, principal.getOrganizationId());
    }

    @GetMapping("/documents")
    public Page<KnowledgeDocumentSummaryResponse> viewDocuments(@AuthenticationPrincipal ResolveUserDetails principal,
                                                                @PageableDefault(
                                                                        size = 20,
                                                                        sort = {"createdAt", "id"},
                                                                        direction = Sort.Direction.DESC)
                                                                Pageable pageable) {
        return agentDocumentService.viewDocuments(principal.getOrganizationId(), pageable);
    }

    @DeleteMapping("/documents/{documentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDocument(@PathVariable Long documentId,
                               @AuthenticationPrincipal ResolveUserDetails principal) {
        agentDocumentService.deleteDocument(documentId, principal.getOrganizationId());
    }
}
