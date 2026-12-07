package com.supportmind.ticket.dto;

import com.supportmind.ticket.Priority;
import com.supportmind.ticket.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTicketRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 5000) String description,
        @NotNull Priority priority,
        @NotNull Status status,
        @Size(max = 50) String category
) {
}
