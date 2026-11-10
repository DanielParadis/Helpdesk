package com.example.demo.service;

import com.example.demo.dto.TicketAccessDto;
import com.example.demo.dto.TicketRequestDto;
import com.example.demo.entity.Message;
import com.example.demo.repository.MessageRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class MessageService {
    private final MessageRepository messageRepository;
    public MessageService(MessageRepository messageRepository){
        this.messageRepository = messageRepository;
    }

    public List<Message> getMessagesByTicket(TicketAccessDto access){
        List<Message> messages = messageRepository.findByTicket(access.getTicket().getId());
        if(!access.getAdmin()){
            messages = messages.stream().filter(m->!m.getInternal()).toList();
        }
        return messages;
    }

    public Message getMessage(Long messageID, TicketAccessDto access) {
        Message message = messageRepository.findById(messageID).orElse(null);
        if(message == null){
            return null;
        }
        if(!Objects.equals(message.getTicket(), access.getTicket().getId())){
            return null;
        }
        if(message.getInternal() && !access.getAdmin()){
            return null;
        }
        return message;
    }

    public Message createMessage(TicketRequestDto request, TicketAccessDto access) {
        if(!Objects.equals(request.getId(), access.getTicket().getId())){
            return null;
        }
        Boolean isInternal = Boolean.TRUE.equals(request.getInternal()) && Boolean.TRUE.equals(access.getAdmin());
        Message message = new Message(
                null,
                request.getId(),
                access.getUser().getId(),
                request.getText(),
                request.getStatus(),
                isInternal,
                LocalDateTime.now()
                );
        return messageRepository.save(message);
    }
}
