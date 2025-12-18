package com.amusement.park.service;

import com.amusement.park.model.Ticket;
import com.amusement.park.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;

    public List<Ticket> getAllTickets() {
        return ticketRepository.findByIsActiveTrue();
    }

    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Билет не найден"));
    }

    public List<Ticket> getTicketsSortedByPrice() {
        return ticketRepository.findByIsActiveTrueOrderByPriceAsc();
    }

    public List<Ticket> getFastPassTickets() {
        return ticketRepository.findByIsActiveTrueAndFastPassIncludedTrue();
    }

    public Ticket saveTicket(Ticket ticket) {
        if (ticket.getIsActive() == null) {
            ticket.setIsActive(true);
        }
        return ticketRepository.save(ticket);
    }

    public void deactivateTicket(Long id) {
        Ticket ticket = getTicketById(id);
        ticket.setIsActive(false);
        ticketRepository.save(ticket);
    }
}