package com.example.demo.dto;

import com.example.demo.entity.AppPermission;
import com.example.demo.entity.Queue;
import com.example.demo.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolePermissionsQueuesResponseDto {
    private Role role;
    private List<AppPermission> permissions;
    private List<Queue> queues;
}
