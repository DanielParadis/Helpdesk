package com.example.demo.controller;

import com.example.demo.dto.LoginRequestDto;
import com.example.demo.dto.RegisterRequestDto;
import com.example.demo.dto.ResponseDto;
import com.example.demo.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }
    @Value("${app.cookie.secure}")
    private boolean secureCookie;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDto request){
        String token = authService.login(request.getEmail(), request.getPassword());
        if(token.isEmpty()) {
            return ResponseEntity.badRequest().body("The provided credentials are incorrect.");
        }
        ResponseCookie jwtCookie = ResponseCookie.from("jwt", token)
                .httpOnly(true)
                .secure(secureCookie)
                .path("/")
                .maxAge(60*60*24)
                .sameSite("Strict")
                .build();
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create("/"))
                .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                .build();
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequestDto request){
        ResponseDto result = authService.register(request.getName(), request.getEmail(), request.getPassword(), request.getVerification());
        return ResponseEntity.status(result.getCode()).body(result.getMessage());
    }

    @GetMapping("/logout")
    public ResponseEntity<?> logout(){
        ResponseCookie jwtCookie = ResponseCookie.from("jwt", "")
                .httpOnly(true)
                .secure(secureCookie)
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .build();
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create("/login.html"))
                .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                .build();
    }
}
