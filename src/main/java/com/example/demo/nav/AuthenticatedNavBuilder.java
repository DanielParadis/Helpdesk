package com.example.demo.nav;

import com.example.demo.dto.LinkDto;
import com.example.demo.dto.UserWithPermissionsDto;
import com.example.demo.service.AuthService;

import java.util.ArrayList;
import java.util.List;

public class AuthenticatedNavBuilder extends NavBuilder{
    private final UserWithPermissionsDto user;
    private final AuthService authService;
    public AuthenticatedNavBuilder(UserWithPermissionsDto user, AuthService authService){
        this.user = user;
        this.authService = authService;
    }

    @Override
    public List<LinkDto> getLinks(){
        List<LinkDto> links = new ArrayList<>();
        links.add(new LinkDto("/index.html", "Home"));
        if(authService.hasPermission(user, "Queue:Admin")){
            links.add(new LinkDto("/queues.html", "Edit Queues"));
        }
        if(authService.hasPermission(user, "Role:Admin")){
            links.add(new LinkDto("/roles.html", "Edit Roles"));
        }
        if(authService.hasPermission(user,"User:Admin")){
            links.add(new LinkDto("/users.html", "Edit Users"));
        }
        links.add(new LinkDto("/submit.html", "Submit a Ticket"));
        if(authService.hasPermission(user, "Report:View")){
            links.add(new LinkDto("/reports.html", "View Reports"));
        }
        links.add(new LinkDto("/api/auth/logout", "Log Out"));
        return links;
    }
}
