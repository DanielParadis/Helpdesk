package com.example.demo.controller;

import com.example.demo.dto.LoginRequestDto;
import com.example.demo.dto.ResponseDto;
import com.example.demo.dto.UserDto;
import com.example.demo.dto.UserWithPermissionsDto;
import com.example.demo.entity.User;
import com.example.demo.service.AuthService;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;
    private final AuthService authService;
    public UserController(UserService userService, AuthService authService){
        this.userService = userService;
        this.authService = authService;
    }

    @GetMapping("")
    ResponseEntity<?> getUsers(@CookieValue(name = "jwt", required = false)String token){
        try {
            authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        return ResponseEntity.ok(userService.getUsers());
    }

    @PutMapping("")
    ResponseEntity<?> updateUser(@CookieValue(name = "jwt", required = false) String token,  @Valid @RequestBody UserDto request){
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        if(!authService.hasPermission(user,"User:Admin")){
            return ResponseEntity.status(403).body("You don't have permissions to perform this action!");
        }
        ResponseDto result = userService.updateUser(request);
        return ResponseEntity.status(result.getCode()).body(result.getMessage());
    }

    @GetMapping("/me")
    ResponseEntity<?> getMe(@CookieValue(name = "jwt", required = false) String token){
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        User u = user.getUser();
        return ResponseEntity.ok(new UserDto(u.getId(), u.getName(), u.getEmail(), u.getDisabled()));
    }

    @PutMapping("/password")
    ResponseEntity<?> setUserPassword(@CookieValue(name = "jwt", required = false) String token, @Valid @RequestBody LoginRequestDto request){
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        if(!authService.hasPermission(user, "User:Admin")){
            return ResponseEntity.status(403).body("You don't have permissions to perform this action!");
        }
        ResponseDto result = userService.setUserPassword(request);
        return ResponseEntity.status(result.getCode()).body(result.getMessage());
    }


}
