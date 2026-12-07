package com.supportmind.ticket.dto;

import com.supportmind.ticket.Priority;
import com.supportmind.ticket.Status;
import com.supportmind.ticket.Ticket;

import java.time.Instant;

public record TicketResponse(
        Long id,
        String title,
        String description,
        String customerEmail,
        Priority priority,
        Status status,
        String category,
        Instant createdAt
) {
    public static TicketResponse from(Ticket t) {
        return new TicketResponse(
                t.getId(), t.getTitle(), t.getDescription(), t.getCustomerEmail(),
                t.getPriority(), t.getStatus(), t.getCategory(), t.getCreatedAt());
    }
}
