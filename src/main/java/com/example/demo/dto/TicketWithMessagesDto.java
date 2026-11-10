package com.example.demo.dto;

import com.example.demo.entity.Message;
import com.example.demo.entity.Ticket;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketWithMessagesDto {
    private Ticket ticket;
    private List<Message> messages;
    private Boolean admin;
    private int code;
}
