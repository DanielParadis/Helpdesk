package com.example.demo.controller;

import com.example.demo.dto.TicketAccessDto;
import com.example.demo.dto.TicketRequestDto;
import com.example.demo.dto.TicketWithMessagesDto;
import com.example.demo.dto.UserWithPermissionsDto;
import com.example.demo.entity.Ticket;
import com.example.demo.service.AuthService;
import com.example.demo.service.TicketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/ticket")
public class TicketController {
    private final AuthService authService;
    private final TicketService ticketService;

    public TicketController(AuthService authService, TicketService ticketService) {
        this.authService = authService;
        this.ticketService = ticketService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> getUserTickets(@CookieValue(name = "jwt", required = false) String token) {
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        List<Ticket> tickets = ticketService.getTickets(user);
        return ResponseEntity.ok(tickets);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTicketWithMessages(@CookieValue(name = "jwt", required = false) String token, @PathVariable Long id) {
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized to view this ticket!");
        }
        TicketWithMessagesDto ticket = ticketService.getTicketWithMessages(id, user);
        switch (ticket.getCode()) {
            case 200:
                break;
            case 401:
                return ResponseEntity.status(401).body("You are not authorized to view this ticket!");
            case 403:
                return ResponseEntity.status(403).body("You don't have permissions to view this ticket!");
            case 404:
                return ResponseEntity.status(404).body("The ticket you are attempting to view doesn't exist!");
            default:
                return ResponseEntity.status(500).body("There was an error processing your request!");
        }
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/new")
    public ResponseEntity<?> submitTicket(@CookieValue(name = "jwt", required = false) String token, @RequestBody TicketRequestDto request) {
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        Ticket ticket = ticketService.createTicket(request, user);
        if(ticket == null){
            return ResponseEntity.status(400).body("Bad request!");
        }
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create("/ticket.html?id=" + ticket.getId().toString()))
                .build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTicket(@CookieValue(name = "jwt", required = false) String token, @RequestBody TicketRequestDto request, @PathVariable Long id) {
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        request.setId(id);
        TicketAccessDto result = ticketService.updateTicket(request, user);
        switch (result.getCode()) {
            case 200:
                break;
            case 400:
                return ResponseEntity.status(400).body("Bad request!");
            case 401:
                return ResponseEntity.status(401).body("You are not authorized to modify this ticket!");
            case 403:
                return ResponseEntity.status(403).body("You don't have permissions to modify this ticket!");
            case 404:
                return ResponseEntity.status(404).body("The ticket you are trying to modify doesn't exist!");
            default:
                return ResponseEntity.status(500).body("There was an error processing your request!");
        }
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create("/ticket.html?id=" + result.getTicket().getId().toString()))
                .build();
    }
}
