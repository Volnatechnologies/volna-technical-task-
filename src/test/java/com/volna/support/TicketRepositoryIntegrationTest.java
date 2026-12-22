package com.volna.support;

import com.volna.support.entity.Priority;
import com.volna.support.entity.Ticket;
import com.volna.support.entity.TicketStatus;
import com.volna.support.repository.TicketRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class TicketRepositoryIntegrationTest {

    @Autowired
    private TicketRepository ticketRepository;

    @Test
    void saveAndFindTicket_shouldPersistTicketInDatabase() {

        Ticket ticket = new Ticket();
        ticket.setCustomerName("Integration Test User");
        ticket.setCustomerEmail("integration@example.com");
        ticket.setTitle("Database integration test");
        ticket.setDescription("Testing actual MySQL persistence.");
        ticket.setPriority(Priority.HIGH);
        ticket.setStatus(TicketStatus.OPEN);

        Ticket savedTicket = ticketRepository.save(ticket);

        assertNotNull(savedTicket.getId());
        assertNotNull(savedTicket.getCreatedAt());
        assertNotNull(savedTicket.getUpdatedAt());

        Optional<Ticket> retrievedTicket =
                ticketRepository.findById(savedTicket.getId());

        assertTrue(retrievedTicket.isPresent());
        assertEquals(
                "Integration Test User",
                retrievedTicket.get().getCustomerName()
        );
        assertEquals(
                Priority.HIGH,
                retrievedTicket.get().getPriority()
        );
        assertEquals(
                TicketStatus.OPEN,
                retrievedTicket.get().getStatus()
        );
    }
}