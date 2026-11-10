package com.example.demo.service;

import com.example.demo.dto.ReportDto;
import com.example.demo.entity.Queue;
import com.example.demo.entity.Ticket;
import com.example.demo.repository.QueueRepository;
import com.example.demo.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class ReportService {
    private final QueueRepository queueRepository;
    private final TicketRepository ticketRepository;

    public ReportService(QueueRepository queueRepository, TicketRepository ticketRepository){
        this.queueRepository = queueRepository;
        this.ticketRepository = ticketRepository;
    }

    public List<ReportDto> getTicketReport(){
        List<Queue> queues = queueRepository.findAll().stream().filter(q -> !q.getSub().equals("All")).toList();
        List<ReportDto> report = new ArrayList<>();
        queues.forEach(q -> {
            List<Ticket> tickets = ticketRepository.findByQueue(q.getId());
            if(tickets.isEmpty()){
                return;
            }
            List<Ticket> openTickets = new ArrayList<>();
            List<Ticket> closedTickets = new ArrayList<>();
            tickets.forEach(t -> {
                if(t.getStatus().equals("Closed") || t.getStatus().equals("Resolved")){
                    closedTickets.add(t);
                } else {
                    openTickets.add(t);
                }
            });
            Duration timeToClose = Duration.ZERO;
            for (Ticket t : closedTickets) {
                timeToClose = timeToClose.plus(Duration.between(t.getSubmissionDate(), t.getModifiedDate()));
            }
            if(!closedTickets.isEmpty()){
                timeToClose = timeToClose.dividedBy(closedTickets.size());
            }
            long days = timeToClose.toDays();
            long hours = timeToClose.toHoursPart();
            long minutes = timeToClose.toMinutesPart();
            long seconds = timeToClose.toSecondsPart();
            String avgTimeToClose = String.format("%dd %02dh %02dm %02ds", days, hours, minutes, seconds);
            report.add(new ReportDto(q.getName() + " / " + q.getSub(),tickets.size(),openTickets.size(), closedTickets.size(), avgTimeToClose));
        });
        report.sort(Comparator.comparing(ReportDto::getName));
        return report;
    }
}
