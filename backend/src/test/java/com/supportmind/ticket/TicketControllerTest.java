package com.supportmind.ticket;

import com.supportmind.ticket.dto.TicketResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Plain MockMvc (standalone) so the test does not depend on Spring Boot test
 * annotations, which moved packages between Boot 3 and Boot 4.
 */
class TicketControllerTest {

    private TicketService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(TicketService.class);
        mvc = MockMvcBuilders.standaloneSetup(new TicketController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private TicketResponse sample(Long id) {
        return new TicketResponse(id, "Login broken", "Cannot sign in", "a@b.com",
                Priority.MEDIUM, Status.OPEN, null, Instant.parse("2026-12-07T10:00:00Z"));
    }

    @Test
    void create_returns201WithLocation() throws Exception {
        when(service.create(any())).thenReturn(sample(1L));

        mvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Login broken","description":"Cannot sign in","customerEmail":"a@b.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tickets/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void create_invalidBody_returns400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","description":"x","customerEmail":"not-an-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.customerEmail").exists());
    }

    @Test
    void create_invalidEnum_returns400() throws Exception {
        mvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"t","description":"d","customerEmail":"a@b.com","priority":"BANANA"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void get_missing_returns404() throws Exception {
        when(service.get(42L)).thenThrow(new TicketNotFoundException(42L));

        mvc.perform(get("/api/tickets/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Ticket not found: 42"));
    }

    @Test
    void list_passesFiltersToService() throws Exception {
        when(service.list(eq(Status.OPEN), eq(Priority.HIGH), eq("login")))
                .thenReturn(List.of(sample(1L), sample(2L)));

        mvc.perform(get("/api/tickets")
                        .param("status", "OPEN")
                        .param("priority", "HIGH")
                        .param("q", "login"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        verify(service).list(Status.OPEN, Priority.HIGH, "login");
    }

    @Test
    void list_badStatus_returns400() throws Exception {
        mvc.perform(get("/api/tickets").param("status", "NOPE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_invalidBody_returns400() throws Exception {
        mvc.perform(put("/api/tickets/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"t","description":"d"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.priority").exists())
                .andExpect(jsonPath("$.errors.status").exists());
    }

    @Test
    void delete_returns204() throws Exception {
        mvc.perform(delete("/api/tickets/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }
}
