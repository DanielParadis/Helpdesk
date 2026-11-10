package com.example.demo.controller;

import com.example.demo.dto.QueueRequestDto;
import com.example.demo.dto.ResponseDto;
import com.example.demo.dto.UserWithPermissionsDto;
import com.example.demo.service.AuthService;
import com.example.demo.service.QueueService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/api/queue")
public class QueueController {
    private final AuthService authService;
    private final QueueService queueService;

    public QueueController(AuthService authService, QueueService queueService){
        this.authService = authService;
        this.queueService = queueService;
    }

    @GetMapping("")
    public ResponseEntity<?> getQueues(@CookieValue(name = "jwt", required = false)String token){
        try {
            authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        return ResponseEntity.ok(queueService.getQueues());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUsersByQueue(@CookieValue(name = "jwt", required = false) String token, @PathVariable Long id){
        try {
            authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        return ResponseEntity.ok(queueService.getUsersByQueue(id));
    }

    @PostMapping("")
    public ResponseEntity<?> createQueue(@CookieValue(name = "jwt", required = false) String token, @Valid @RequestBody QueueRequestDto req){
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        if(!authService.hasPermission(user, "Queue:Admin")){
            return ResponseEntity.status(403).body("You don't have permissions to perform this action!");
        }
        ResponseDto result = queueService.createQueue(req);
        return ResponseEntity.status(result.getCode()).body(result.getMessage());
    }

    @PutMapping("")
    public ResponseEntity<?> updateQueue(@CookieValue(name = "jwt", required = false) String token, @Valid @RequestBody QueueRequestDto req){
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        if(!authService.hasPermission(user, "Queue:Admin")){
            return ResponseEntity.status(403).body("You don't have permissions to perform this action!");
        }
        ResponseDto result = queueService.updateQueue(req);
        return ResponseEntity.status(result.getCode()).body(result.getMessage());
    }
}
