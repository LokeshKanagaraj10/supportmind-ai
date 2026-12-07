package com.supportmind.ticket;

import com.supportmind.ticket.dto.CreateTicketRequest;
import com.supportmind.ticket.dto.TicketResponse;
import com.supportmind.ticket.dto.UpdateTicketRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TicketService {

    private final TicketRepository repository;

    public TicketService(TicketRepository repository) {
        this.repository = repository;
    }

    public TicketResponse create(CreateTicketRequest request) {
        Ticket ticket = new Ticket();
        ticket.setTitle(request.title().trim());
        ticket.setDescription(request.description().trim());
        ticket.setCustomerEmail(request.customerEmail().trim());
        ticket.setPriority(request.priority() != null ? request.priority() : Priority.MEDIUM);
        ticket.setStatus(Status.OPEN);
        ticket.setCategory(request.category());
        return TicketResponse.from(repository.save(ticket));
    }

    @Transactional(readOnly = true)
    public TicketResponse get(Long id) {
        return TicketResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> list(Status status, Priority priority, String keyword) {
        Specification<Ticket> spec = (root, query, cb) -> cb.conjunction();

        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (priority != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("priority"), priority));
        }
        if (keyword != null && !keyword.isBlank()) {
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern)));
        }

        return repository.findAll(spec, Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(TicketResponse::from)
                .toList();
    }

    public TicketResponse update(Long id, UpdateTicketRequest request) {
        Ticket ticket = find(id);
        ticket.setTitle(request.title().trim());
        ticket.setDescription(request.description().trim());
        ticket.setPriority(request.priority());
        ticket.setStatus(request.status());
        ticket.setCategory(request.category());
        return TicketResponse.from(repository.save(ticket));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new TicketNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private Ticket find(Long id) {
        return repository.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
    }
}
