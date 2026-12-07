package com.supportmind.ticket;

import com.supportmind.ticket.dto.CreateTicketRequest;
import com.supportmind.ticket.dto.TicketResponse;
import com.supportmind.ticket.dto.UpdateTicketRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository repository;

    @InjectMocks
    private TicketService service;

    @Test
    void create_setsDefaultStatusOpenAndPriorityMedium() {
        when(repository.save(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));

        TicketResponse result = service.create(
                new CreateTicketRequest("  Login broken ", "Cannot sign in", "a@b.com", null, null));

        assertThat(result.status()).isEqualTo(Status.OPEN);
        assertThat(result.priority()).isEqualTo(Priority.MEDIUM);
        assertThat(result.title()).isEqualTo("Login broken");
    }

    @Test
    void create_keepsPriorityWhenProvided() {
        when(repository.save(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));

        TicketResponse result = service.create(
                new CreateTicketRequest("Outage", "Site down", "a@b.com", Priority.URGENT, "technical"));

        assertThat(result.priority()).isEqualTo(Priority.URGENT);
        assertThat(result.category()).isEqualTo("technical");
    }

    @Test
    void get_throwsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(99L))
                .isInstanceOf(TicketNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void update_changesFields() {
        Ticket existing = new Ticket();
        existing.setTitle("Old");
        existing.setDescription("Old desc");
        existing.setCustomerEmail("a@b.com");
        existing.setPriority(Priority.LOW);
        existing.setStatus(Status.OPEN);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));

        TicketResponse result = service.update(1L,
                new UpdateTicketRequest("New", "New desc", Priority.HIGH, Status.RESOLVED, "billing"));

        assertThat(result.title()).isEqualTo("New");
        assertThat(result.priority()).isEqualTo(Priority.HIGH);
        assertThat(result.status()).isEqualTo(Status.RESOLVED);
        assertThat(result.category()).isEqualTo("billing");
    }

    @Test
    void delete_throwsWhenMissing_andDoesNotDelete() {
        when(repository.existsById(5L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(5L)).isInstanceOf(TicketNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    void delete_removesExistingTicket() {
        when(repository.existsById(5L)).thenReturn(true);

        service.delete(5L);

        verify(repository).deleteById(5L);
    }
}
