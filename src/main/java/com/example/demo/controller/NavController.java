package com.example.demo.controller;

import com.example.demo.dto.UserWithPermissionsDto;
import com.example.demo.nav.AuthenticatedNavBuilder;
import com.example.demo.nav.NavBuilder;
import com.example.demo.nav.UnauthenticatedNavBuilder;
import com.example.demo.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/nav")
public class NavController {
    private final AuthService authService;
    public NavController(AuthService authService){
        this.authService = authService;
    }

    @GetMapping("")
    public ResponseEntity<?> getLinks(@CookieValue(name = "jwt", required = false)String token){
        NavBuilder navBuilder;
        try {
            UserWithPermissionsDto user = authService.auth(token);
            navBuilder = new AuthenticatedNavBuilder(user, authService);
        } catch (Exception e) {
            navBuilder = new UnauthenticatedNavBuilder();
        }
        return ResponseEntity.ok(navBuilder.getLinks());
    }
}
