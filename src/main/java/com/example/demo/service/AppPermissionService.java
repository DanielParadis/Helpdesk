package com.example.demo.service;

import com.example.demo.entity.AppPermission;
import com.example.demo.repository.AppPermissionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppPermissionService {
    private final AppPermissionRepository appPermissionRepository;

    public AppPermissionService(AppPermissionRepository appPermissionRepository){
        this.appPermissionRepository = appPermissionRepository;
    }

    public List<AppPermission> getPermissions(){
        return appPermissionRepository.findAll();
    }
}
