
package com.volna.support.service;

import com.volna.support.dto.CreateTicketRequest;
import com.volna.support.dto.UpdateTicketRequest;
import com.volna.support.dto.UpdateTicketStatusRequest;
import com.volna.support.dto.TicketResponse;
import com.volna.support.entity.Priority;
import com.volna.support.entity.Ticket;
import com.volna.support.entity.TicketStatus;
import com.volna.support.repository.TicketRepository;
import com.volna.support.exception.ResourceNotFoundException;
import com.volna.support.exception.InvalidTicketStateException;
import com.volna.support.exception.TicketDeletionNotAllowedException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @InjectMocks
    private TicketService ticketService;

    @Test
    void createTicket_shouldCreateTicketWithOpenStatus() {

        CreateTicketRequest request = new CreateTicketRequest();
        request.setCustomerName("Rahul Sharma");
        request.setCustomerEmail("rahul@example.com");
        request.setTitle("Unable to access account");
        request.setDescription("Customer cannot log in after resetting password.");
        request.setPriority(Priority.HIGH);

        when(ticketRepository.save(any(Ticket.class)))
                .thenAnswer(invocation -> {
                    Ticket ticket = invocation.getArgument(0);
                    return ticket;
                });

        TicketResponse response = ticketService.createTicket(request);

        assertNotNull(response);
        assertEquals("Rahul Sharma", response.getCustomerName());
        assertEquals("rahul@example.com", response.getCustomerEmail());
        assertEquals(Priority.HIGH, response.getPriority());
        assertEquals(TicketStatus.OPEN, response.getStatus());

        verify(ticketRepository, times(1)).save(any(Ticket.class));
    }

    @Test
    void getTicketById_shouldReturnTicketWhenFound() {

    Ticket ticket = new Ticket();
    ticket.setCustomerName("Rahul Sharma");
    ticket.setCustomerEmail("rahul@example.com");
    ticket.setTitle("Unable to access account");
    ticket.setDescription("Customer cannot log in after resetting password.");
    ticket.setPriority(Priority.HIGH);
    ticket.setStatus(TicketStatus.OPEN);

    when(ticketRepository.findById(1L))
            .thenReturn(Optional.of(ticket));

    TicketResponse response = ticketService.getTicketById(1L);

    assertNotNull(response);
    assertEquals("Rahul Sharma", response.getCustomerName());
    assertEquals(TicketStatus.OPEN, response.getStatus());

    verify(ticketRepository, times(1)).findById(1L);
    }

    @Test
    void getTicketById_shouldThrowExceptionWhenNotFound() {

    when(ticketRepository.findById(999L))
            .thenReturn(Optional.empty());

    ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> ticketService.getTicketById(999L)
    );

    assertEquals(
            "Ticket not found with id: 999",
            exception.getMessage()
    );

    verify(ticketRepository, times(1)).findById(999L);
    }

    @Test
    void updateTicket_shouldUpdateDetailsAndPreserveStatus() {

    Ticket ticket = new Ticket();
    ticket.setCustomerName("Rahul Sharma");
    ticket.setCustomerEmail("rahul@example.com");
    ticket.setTitle("Unable to access account");
    ticket.setDescription("Customer cannot log in after resetting password.");
    ticket.setPriority(Priority.HIGH);
    ticket.setStatus(TicketStatus.IN_PROGRESS);

    UpdateTicketRequest request = new UpdateTicketRequest();
    request.setCustomerName("Rahul Sharma");
    request.setCustomerEmail("rahul.updated@example.com");
    request.setTitle("Account login issue after password reset");
    request.setDescription("Customer is still unable to access the account after resetting the password.");
    request.setPriority(Priority.MEDIUM);

    when(ticketRepository.findById(1L))
            .thenReturn(Optional.of(ticket));

    when(ticketRepository.save(any(Ticket.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    TicketResponse response = ticketService.updateTicket(1L, request);

    assertEquals("rahul.updated@example.com", response.getCustomerEmail());
    assertEquals(Priority.MEDIUM, response.getPriority());
    assertEquals(TicketStatus.IN_PROGRESS, response.getStatus());

    verify(ticketRepository, times(1)).findById(1L);
    verify(ticketRepository, times(1)).save(any(Ticket.class));
    }

    @Test
void updateTicketStatus_shouldAllowValidTransition() {

    Ticket ticket = new Ticket();
    ticket.setStatus(TicketStatus.OPEN);

    UpdateTicketStatusRequest request = new UpdateTicketStatusRequest();
    request.setStatus(TicketStatus.IN_PROGRESS);

    when(ticketRepository.findById(1L))
            .thenReturn(Optional.of(ticket));

    when(ticketRepository.save(any(Ticket.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

    TicketResponse response =
            ticketService.updateTicketStatus(1L, request);

    assertEquals(TicketStatus.IN_PROGRESS, response.getStatus());

    verify(ticketRepository).save(any(Ticket.class));
}

    @Test
    void updateTicketStatus_shouldRejectInvalidTransition() {

    Ticket ticket = new Ticket();
    ticket.setStatus(TicketStatus.IN_PROGRESS);

    UpdateTicketStatusRequest request = new UpdateTicketStatusRequest();
    request.setStatus(TicketStatus.CLOSED);

    when(ticketRepository.findById(1L))
            .thenReturn(Optional.of(ticket));

    InvalidTicketStateException exception = assertThrows(
            InvalidTicketStateException.class,
            () -> ticketService.updateTicketStatus(1L, request)
    );

    assertTrue(exception.getMessage().contains("Invalid ticket status transition"));

    verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void deleteTicket_shouldDeleteClosedTicket() {

    Ticket ticket = new Ticket();
    ticket.setStatus(TicketStatus.CLOSED);

    when(ticketRepository.findById(1L))
            .thenReturn(Optional.of(ticket));

    ticketService.deleteTicket(1L);

    verify(ticketRepository).delete(ticket);
    }

    @Test
    void deleteTicket_shouldRejectOpenTicketDeletion() {

    Ticket ticket = new Ticket();
    ticket.setStatus(TicketStatus.OPEN);

    when(ticketRepository.findById(1L))
            .thenReturn(Optional.of(ticket));

    assertThrows(
            TicketDeletionNotAllowedException.class,
            () -> ticketService.deleteTicket(1L)
    );

    verify(ticketRepository, never()).delete(any(Ticket.class));
    }
}
