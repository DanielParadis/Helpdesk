package com.example.demo.dto;

import com.example.demo.entity.Ticket;
import com.example.demo.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketAccessDto {
    private Ticket ticket;
    private User user;
    private Boolean admin;
    private int code;
}
