package com.supportmind.ticket.dto;

import com.supportmind.ticket.Priority;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 5000) String description,
        @NotBlank @Email String customerEmail,
        Priority priority,          // optional, defaults to MEDIUM
        @Size(max = 50) String category
) {
}
