package com.example.demo.controller;

import com.example.demo.dto.UserWithPermissionsDto;
import com.example.demo.service.AppPermissionService;
import com.example.demo.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api/permission")
public class AppPermissionController {
    private final AppPermissionService appPermissionService;
    private final AuthService authService;

    public AppPermissionController(AppPermissionService appPermissionService, AuthService authService){
        this.appPermissionService = appPermissionService;
        this.authService = authService;
    }

    @GetMapping("")
    public ResponseEntity<?> getPermissions(@CookieValue(name = "jwt", required = false) String jwt){
        UserWithPermissionsDto user;
        try {
            user = authService.auth(jwt);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        if(!authService.hasPermission(user, "Role:Admin")){
            return ResponseEntity.status(403).body("You don't have permissions to perform this action!");
        }
        return ResponseEntity.ok(appPermissionService.getPermissions());
    }
}
