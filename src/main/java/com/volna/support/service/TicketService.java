package com.volna.support.service;

import com.volna.support.dto.CreateTicketRequest;
import com.volna.support.dto.UpdateTicketRequest;
import com.volna.support.dto.TicketResponse;
import com.volna.support.dto.UpdateTicketStatusRequest;
import com.volna.support.entity.Priority;
import com.volna.support.entity.Ticket;
import com.volna.support.entity.TicketStatus;
import com.volna.support.repository.TicketRepository;
import com.volna.support.exception.ResourceNotFoundException;
import com.volna.support.exception.InvalidTicketStateException;
import com.volna.support.exception.TicketDeletionNotAllowedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public TicketResponse createTicket(CreateTicketRequest request) {

    Ticket ticket = new Ticket();

    ticket.setCustomerName(request.getCustomerName());
    ticket.setCustomerEmail(request.getCustomerEmail());
    ticket.setTitle(request.getTitle());
    ticket.setDescription(request.getDescription());
    ticket.setPriority(request.getPriority());

    ticket.setStatus(TicketStatus.OPEN);

    Ticket savedTicket = ticketRepository.save(ticket);

    return new TicketResponse(savedTicket);
}

public List<TicketResponse> getAllTickets() {

    return ticketRepository.findAll()
            .stream()
            .map(TicketResponse::new)
            .collect(Collectors.toList());
}

public TicketResponse getTicketById(Long id) {

    Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Ticket not found with id: " + id));

    return new TicketResponse(ticket);
}

public List<TicketResponse> getFilteredTickets(
        TicketStatus status,
        Priority priority) {

    List<Ticket> tickets;

    if (status != null && priority != null) {
        tickets = ticketRepository.findByStatusAndPriority(status, priority);
    } else if (status != null) {
        tickets = ticketRepository.findByStatus(status);
    } else if (priority != null) {
        tickets = ticketRepository.findByPriority(priority);
    } else {
        tickets = ticketRepository.findAll();
    }

    return tickets.stream()
            .map(TicketResponse::new)
            .collect(Collectors.toList());
}

public TicketResponse updateTicket(Long id, UpdateTicketRequest request) {

    Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Ticket not found with id: " + id));

    ticket.setCustomerName(request.getCustomerName());
    ticket.setCustomerEmail(request.getCustomerEmail());
    ticket.setTitle(request.getTitle());
    ticket.setDescription(request.getDescription());
    ticket.setPriority(request.getPriority());

    Ticket updatedTicket = ticketRepository.save(ticket);

    return new TicketResponse(updatedTicket);
}

public TicketResponse updateTicketStatus(
        Long id,
        UpdateTicketStatusRequest request) {

    Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Ticket not found with id: " + id));

    TicketStatus currentStatus = ticket.getStatus();
    TicketStatus newStatus = request.getStatus();

    boolean isValidTransition =
            (currentStatus == TicketStatus.OPEN
                    && newStatus == TicketStatus.IN_PROGRESS)
            || (currentStatus == TicketStatus.IN_PROGRESS
                    && newStatus == TicketStatus.RESOLVED)
            || (currentStatus == TicketStatus.RESOLVED
                    && (newStatus == TicketStatus.IN_PROGRESS
                    || newStatus == TicketStatus.CLOSED));

    if (!isValidTransition) {
       throw new InvalidTicketStateException(
        "Invalid ticket status transition from "
                + currentStatus + " to " + newStatus);
    }

    ticket.setStatus(newStatus);

    Ticket updatedTicket = ticketRepository.save(ticket);

    return new TicketResponse(updatedTicket);
}

public void deleteTicket(Long id) {

    Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Ticket not found with id: " + id));

    if (ticket.getStatus() != TicketStatus.CLOSED) {
        throw new TicketDeletionNotAllowedException(
        "Only CLOSED tickets can be deleted");
    }

    ticketRepository.delete(ticket);
}

}