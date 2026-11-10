package com.example.demo.repository;

import com.example.demo.entity.AppPermission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppPermissionRepository extends JpaRepository<AppPermission, Long> {
    AppPermission findByName(String name);
    List<AppPermission> findByNameIn(List<String> names);
    List<AppPermission> findByIdIn(List<Long> ids);
}
