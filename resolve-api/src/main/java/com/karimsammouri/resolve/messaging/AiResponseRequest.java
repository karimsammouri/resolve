package com.karimsammouri.resolve.messaging;

public record AiResponseRequest(
        Long ticketId,
        Long organizationId,
        String subject,
        String customerMessage
) {}
