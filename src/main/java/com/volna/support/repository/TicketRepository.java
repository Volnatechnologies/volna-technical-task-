package com.volna.support.repository;

import com.volna.support.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import com.volna.support.entity.Priority;
import com.volna.support.entity.TicketStatus;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByStatus(TicketStatus status);

    List<Ticket> findByPriority(Priority priority);

    List<Ticket> findByStatusAndPriority(
        TicketStatus status,
        Priority priority
    );

}
