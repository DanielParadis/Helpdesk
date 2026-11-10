package com.example.demo.repository;

import com.example.demo.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findBySubmitter(Long submitter);
    List<Ticket> findByAssigned(Long assigned);
    List<Ticket> findByQueueIn(List<Long> queues);
    List<Ticket> findByQueue(Long queueId);
}
