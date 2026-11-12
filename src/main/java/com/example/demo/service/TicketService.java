package com.example.demo.service;

import com.example.demo.dto.TicketAccessDto;
import com.example.demo.dto.TicketRequestDto;
import com.example.demo.dto.TicketWithMessagesDto;
import com.example.demo.dto.UserWithPermissionsDto;
import com.example.demo.entity.Message;
import com.example.demo.entity.Queue;
import com.example.demo.entity.Ticket;
import com.example.demo.repository.QueueRepository;
import com.example.demo.repository.TicketRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class TicketService {
    private final TicketRepository ticketRepository;
    private final QueueRepository queueRepository;
    private final MessageService messageService;
    public TicketService(TicketRepository ticketRepository, QueueRepository queueRepository ,MessageService messageService){
        this.ticketRepository = ticketRepository;
        this.queueRepository = queueRepository;
        this.messageService = messageService;
    }

    public List<Ticket> getTickets(UserWithPermissionsDto user){
        List<Ticket> submittedTickets = ticketRepository.findBySubmitter(user.getUser().getId());
        List<Ticket> assignedTickets = ticketRepository.findByAssigned(user.getUser().getId());
        List<Ticket> queueTickets = ticketRepository.findByQueueIn(user.getQueues());

        Set<Ticket> ticketSet = new HashSet<>();
        ticketSet.addAll(submittedTickets);
        ticketSet.addAll(assignedTickets);
        ticketSet.addAll(queueTickets);
        return ticketSet.stream().toList();
    }

    public TicketAccessDto getTicket(Long ticketId, UserWithPermissionsDto user){
        if(ticketId == null || user == null){
            return new TicketAccessDto(null, null, false, 401);
        }
        Ticket ticket = ticketRepository.findById(ticketId).orElse(null);
        if(ticket == null) return new TicketAccessDto(null,null,false,404);
        boolean isAdmin = user.getQueues().stream().anyMatch(q -> q.equals(ticket.getQueue()));
        if(Objects.equals(ticket.getAssigned(), user.getUser().getId())) {
            isAdmin = true;
        }
        if(isAdmin || Objects.equals(ticket.getSubmitter(), user.getUser().getId())){
            return new TicketAccessDto(ticket,user.getUser(),isAdmin, 200);
        }
        return new TicketAccessDto(null, null, false, 403);
    }

    public TicketWithMessagesDto getTicketWithMessages(Long ticketId, UserWithPermissionsDto user) {
        TicketAccessDto access = getTicket(ticketId, user);
        if(access.getCode() != 200){
            return new TicketWithMessagesDto(null, null, null, access.getCode());
        }
        List<Message> messages = messageService.getMessagesByTicket(access);
        return new TicketWithMessagesDto(access.getTicket(), messages, access.getAdmin(), 200);
    }

    public Ticket createTicket(TicketRequestDto request, UserWithPermissionsDto user){
        if(request.getTitle().isBlank() || request.getText().isBlank()){
            return null;
        }
        LocalDateTime time = LocalDateTime.now();
        request.setTime(time);
        Queue defaultQueue = queueRepository.findByNameAndSub("Default", "Default");
        Ticket ticket = new Ticket(
                null,
                request.getTitle(),
                user.getUser().getId(),
                user.getUser().getId(),
                defaultQueue.getId(),
                null,
                "Open",
                time,
                time);
        Ticket result = ticketRepository.save(ticket);
        TicketAccessDto access = new TicketAccessDto(result, user.getUser(), false, 200);
        request.setId(result.getId());
        request.setStatus("Open");
        messageService.createMessage(request, access);
        return result;
    }

    public TicketAccessDto updateTicket(TicketRequestDto requestDTO, UserWithPermissionsDto user){
        TicketAccessDto access = getTicket(requestDTO.getId(), user);
        if(access.getCode() != 200){
            return access;
        }
        if(requestDTO.getText().isBlank()){
            access.setCode(400);
            return access;
        }
        Ticket ticket = access.getTicket();
        LocalDateTime time = LocalDateTime.now();
        ticket.setModifiedDate(time);
        requestDTO.setTime(time);
        if(access.getAdmin()) {
            ticket.setStatus(requestDTO.getStatus());
            ticket.setQueue(requestDTO.getQueue());
            ticket.setAssigned(requestDTO.getAssigned());
        } else {
            ticket.setStatus("User Response");
            requestDTO.setStatus("User Response");
        }
        messageService.createMessage(requestDTO, access);
        access.setTicket(ticketRepository.save(ticket));
        return access;
    }
}
