package com.example.demo.controller;

import com.example.demo.dto.UserWithPermissionsDto;
import com.example.demo.service.AuthService;
import com.example.demo.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api/report")
public class ReportController {
    private final AuthService authService;
    private final ReportService reportService;

    public ReportController(AuthService authService, ReportService reportService){
        this.authService = authService;
        this.reportService = reportService;
    }

    @GetMapping("")
    public ResponseEntity<?> getReport(@CookieValue(name = "jwt", required = false) String token){
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        if(!authService.hasPermission(user, "Report:View")){
            return ResponseEntity.status(403).body("You don't have permissions to perform this action!");
        }
        return ResponseEntity.ok(reportService.getTicketReport());
    }
}
