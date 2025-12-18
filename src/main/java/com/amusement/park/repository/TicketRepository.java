package com.amusement.park.repository;

import com.amusement.park.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByIsActiveTrue();
    List<Ticket> findByIsActiveTrueOrderByPriceAsc();
    List<Ticket> findByIsActiveTrueAndFastPassIncludedTrue();
}