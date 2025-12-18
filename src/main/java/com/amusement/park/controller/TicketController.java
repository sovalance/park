package com.amusement.park.controller;

import com.amusement.park.model.Ticket;
import com.amusement.park.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Tag(name = "Билеты", description = "API для работы с билетами")
@CrossOrigin(origins = "*")
public class TicketController {

    private final TicketService ticketService;

    @GetMapping
    @Operation(summary = "Получить все активные билеты")
    public ResponseEntity<List<Ticket>> getAllTickets() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить билет по ID")
    public ResponseEntity<Ticket> getTicketById(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.getTicketById(id));
    }

    @GetMapping("/sorted")
    @Operation(summary = "Получить билеты отсортированные по цене")
    public ResponseEntity<List<Ticket>> getTicketsSortedByPrice() {
        return ResponseEntity.ok(ticketService.getTicketsSortedByPrice());
    }

    @GetMapping("/fast-pass")
    @Operation(summary = "Получить билеты с Fast Pass")
    public ResponseEntity<List<Ticket>> getFastPassTickets() {
        return ResponseEntity.ok(ticketService.getFastPassTickets());
    }

    @PostMapping
    @Operation(summary = "Создать новый билет")
    public ResponseEntity<Ticket> createTicket(@RequestBody Ticket ticket) {
        return ResponseEntity.ok(ticketService.saveTicket(ticket));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить билет")
    public ResponseEntity<Ticket> updateTicket(@PathVariable Long id, @RequestBody Ticket ticket) {
        ticket.setId(id);
        return ResponseEntity.ok(ticketService.saveTicket(ticket));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Деактивировать билет")
    public ResponseEntity<Void> deactivateTicket(@PathVariable Long id) {
        ticketService.deactivateTicket(id);
        return ResponseEntity.ok().build();
    }
}