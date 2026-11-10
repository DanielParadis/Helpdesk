package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TicketRequestDto {
    private Long id;
    private String title;
    private Long queue;
    private Long assigned;
    private String status;
    private String text;
    private Boolean internal = false;
    private LocalDateTime time;
}
