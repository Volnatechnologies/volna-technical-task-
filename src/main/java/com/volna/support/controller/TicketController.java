package com.volna.support.controller;

import com.volna.support.dto.CreateTicketRequest;
import com.volna.support.dto.UpdateTicketRequest;
import com.volna.support.dto.TicketResponse;
import com.volna.support.dto.UpdateTicketStatusRequest;
import com.volna.support.entity.Priority;
import com.volna.support.entity.TicketStatus;
import com.volna.support.service.TicketService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(
            @Valid @RequestBody CreateTicketRequest request) {

        TicketResponse response = ticketService.createTicket(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<TicketResponse>> getTickets(
        @RequestParam(required = false) TicketStatus status,
        @RequestParam(required = false) Priority priority) {

        List<TicketResponse> tickets =
            ticketService.getFilteredTickets(status, priority);

        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getTicketById(
        @PathVariable Long id) {

        TicketResponse ticket = ticketService.getTicketById(id);

        return ResponseEntity.ok(ticket);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TicketResponse> updateTicket(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketRequest request) {

        TicketResponse updatedTicket =
                ticketService.updateTicket(id, request);

        return ResponseEntity.ok(updatedTicket);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TicketResponse> updateTicketStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketStatusRequest request) {

        TicketResponse updatedTicket =
                ticketService.updateTicketStatus(id, request);

        return ResponseEntity.ok(updatedTicket);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTicket(@PathVariable Long id) {

        ticketService.deleteTicket(id);

        return ResponseEntity.noContent().build();
    }
}