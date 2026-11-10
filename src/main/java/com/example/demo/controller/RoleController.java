package com.example.demo.controller;

import com.example.demo.dto.*;
import com.example.demo.service.AuthService;
import com.example.demo.service.RoleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/role")
public class RoleController {
    private final AuthService authService;
    private final RoleService roleService;

    public RoleController(AuthService authService, RoleService roleService){
        this.authService = authService;
        this.roleService = roleService;
    }

    @GetMapping("")
    public ResponseEntity<?> getRoles(@CookieValue(name = "jwt", required = false) String token){
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        if(!authService.hasPermissionIn(user, List.of("User:Admin", "Queue:Admin", "Role:Admin"))){
            return ResponseEntity.status(403).body("You don't have permissions to perform this action!");
        }
        RoleListResponseDto result = roleService.getRoles();
        if(result.getCode() != 200){
            return ResponseEntity.status(result.getCode()).body(result.getMessage());
        }
        return ResponseEntity.ok(result.getRoles());
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<?> getRolesByUser(@CookieValue(name = "jwt", required = false) String token, @PathVariable Long id){
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e){
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        if(!authService.hasPermission(user, "User:Admin")){
            return ResponseEntity.status(403).body("You don't have permissions to perform this action!");
        }
        RoleListResponseDto result = roleService.getRolesByUser(id);
        if(result.getCode() != 200){
            return ResponseEntity.status(result.getCode()).body(result.getMessage());
        }
        return ResponseEntity.ok(roleService.getRolesByUser(id).getRoles());
    }

    @PutMapping("/user")
    public ResponseEntity<?> setRoles(@CookieValue(name = "jwt", required = false) String token, @RequestBody UserRoleRequestDto request){
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        if(!authService.hasPermission(user, "User:Admin")){
            return ResponseEntity.status(403).body("You don't have permissions to perform this action!");
        }
        ResponseDto result = roleService.setRoles(request);
        return ResponseEntity.status(result.getCode()).body(result.getMessage());
    }

    @GetMapping("{id}")
    public ResponseEntity<?> getRolePermissionsQueues(@CookieValue(name = "jwt", required = false) String token, @PathVariable Long id){
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        if(!authService.hasPermission(user, "Role:Admin")){
            return ResponseEntity.status(403).body("You don't have permissions to perform this action!");
        }
        RolePermissionsQueuesResponseDto result = roleService.getRolePermissionsQueues(id);
        if(result.getRole() == null){
            return ResponseEntity.status(404).body("Role not found!");
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("")
    public ResponseEntity<?> createRole(@CookieValue(name = "jwt", required = false) String token, @Valid @RequestBody RolePermissionsQueuesRequestDto req){
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        if(!authService.hasPermission(user, "Role:Admin")){
            return ResponseEntity.status(403).body("You don't have permissions to perform this action!");
        }
        ResponseDto result = roleService.createRole(req);
        return ResponseEntity.status(result.getCode()).body(result.getMessage());
    }

    @PutMapping("")
    public ResponseEntity<?> updateRole(@CookieValue(name = "jwt", required = false) String token, @Valid @RequestBody RolePermissionsQueuesRequestDto req){
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        if(!authService.hasPermission(user, "Role:Admin")){
            return ResponseEntity.status(403).body("You don't have permissions to perform this action!");
        }
        ResponseDto result = roleService.updateRole(req);
        return ResponseEntity.status(result.getCode()).body(result.getMessage());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRole(@CookieValue(name = "jwt", required = false) String token, @PathVariable Long id){
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        if(!authService.hasPermission(user, "Role:Admin")){
            return ResponseEntity.status(403).body("You don't have permissions to perform this action!");
        }
        ResponseDto result = roleService.deleteRole(id);
        return ResponseEntity.status(result.getCode()).body(result.getMessage());
    }

    @GetMapping("/queue/{id}")
    public ResponseEntity<?> getRolesByQueue(@CookieValue(name = "jwt", required = false) String token, @PathVariable Long id){
        UserWithPermissionsDto user;
        try {
            user = authService.auth(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("You are not authorized!");
        }
        if(!authService.hasPermission(user, "Queue:Admin")){
            return ResponseEntity.status(403).body("You don't have permissions to perform this action!");
        }
        RoleListResponseDto roles = roleService.getRolesByQueue(id);
        if(roles.getCode() != 200){
            return ResponseEntity.status(roles.getCode()).body(roles.getMessage());
        }
        return ResponseEntity.ok(roles.getRoles());
    }

}
