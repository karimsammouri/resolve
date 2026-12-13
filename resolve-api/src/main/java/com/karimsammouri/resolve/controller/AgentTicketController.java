package com.karimsammouri.resolve.controller;

import com.karimsammouri.resolve.dto.request.AgentMessageRequest;
import com.karimsammouri.resolve.dto.response.AgentMessageResponse;
import com.karimsammouri.resolve.dto.response.AgentTicketResponse;
import com.karimsammouri.resolve.dto.response.AgentTicketSummaryResponse;
import com.karimsammouri.resolve.dto.response.AssignableAgentResponse;
import com.karimsammouri.resolve.enums.TicketStatus;
import com.karimsammouri.resolve.security.ResolveUserDetails;
import com.karimsammouri.resolve.service.AgentTicketService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agent")
public class AgentTicketController {
    private final AgentTicketService agentTicketService;

    public AgentTicketController(AgentTicketService agentTicketService) {
        this.agentTicketService = agentTicketService;
    }

    @GetMapping("/tickets/{ticketId}")
    public AgentTicketResponse viewTicket(@PathVariable Long ticketId,
                                          @AuthenticationPrincipal ResolveUserDetails principal) {
        return agentTicketService.viewTicket(ticketId, principal.getOrganizationId());
    }

    @GetMapping("/tickets")
    public Page<AgentTicketSummaryResponse> viewTickets(@AuthenticationPrincipal ResolveUserDetails principal,
                                                        @RequestParam(required = false) @Size(max = 100) String search,
                                                        @PageableDefault(
                                                                size = 20,
                                                                sort = {"updatedAt", "id"},
                                                                direction = Sort.Direction.DESC) Pageable pageable) {
        return agentTicketService.viewTickets(principal.getOrganizationId(), search, pageable);
    }

    @PostMapping("/tickets/{ticketId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public AgentMessageResponse addMessage(@PathVariable Long ticketId,
                                           @AuthenticationPrincipal ResolveUserDetails principal,
                                           @Valid @RequestBody AgentMessageRequest request) {
        return agentTicketService.addMessage(
                ticketId,
                principal.getId(),
                principal.getOrganizationId(),
                principal.getName(),
                request);
    }

    @PatchMapping("/tickets/{ticketId}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeStatus(@PathVariable Long ticketId,
                             @AuthenticationPrincipal ResolveUserDetails principal,
                             @RequestParam TicketStatus targetStatus) {
        agentTicketService.changeStatus(ticketId, principal.getId(), principal.getOrganizationId(), targetStatus);
    }

    @GetMapping("/assignable-agents")
    public List<AssignableAgentResponse> viewAssignableAgents(@AuthenticationPrincipal ResolveUserDetails principal) {
        return agentTicketService.viewAssignableAgents(principal.getOrganizationId());
    }

    @PatchMapping("/tickets/{ticketId}/assigned-agent")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignAgent(@PathVariable Long ticketId,
                            @AuthenticationPrincipal ResolveUserDetails principal,
                            @RequestParam(required = false) Long targetAgentId) {
        agentTicketService.assignAgent(ticketId, principal.getOrganizationId(), targetAgentId);
    }

    @PatchMapping("/tickets/{ticketId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAsRead(@PathVariable Long ticketId,
                           @AuthenticationPrincipal ResolveUserDetails principal) {
        agentTicketService.markAsRead(ticketId, principal.getOrganizationId());
    }
}
