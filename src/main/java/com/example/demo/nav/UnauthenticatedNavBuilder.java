package com.example.demo.nav;

import com.example.demo.dto.LinkDto;

import java.util.ArrayList;
import java.util.List;

public class UnauthenticatedNavBuilder extends NavBuilder{
    public List<LinkDto> getLinks(){
        List<LinkDto> links = new ArrayList<>();
        links.add(new LinkDto("/login.html", "Login"));
        links.add(new LinkDto("/register.html", "Register"));
        return links;
    }
}
