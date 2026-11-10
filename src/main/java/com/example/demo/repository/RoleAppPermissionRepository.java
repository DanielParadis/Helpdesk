package com.example.demo.repository;

import com.example.demo.entity.RoleAppPermission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoleAppPermissionRepository extends JpaRepository<RoleAppPermission, Long> {
    List<RoleAppPermission> findByRoleIdIn(List<Long> roleIds);
    List<RoleAppPermission> findByRoleId(Long roleId);
    RoleAppPermission findByRoleIdAndAppPermissionId(Long roleId, Long appPermissionId);
    List<RoleAppPermission> findByAppPermissionId(Long appPermissionId);
    void deleteByRoleId(Long roleId);
}
