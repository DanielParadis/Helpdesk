package com.example.demo.dto;

import com.example.demo.entity.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserWithPermissionsDto {
    private User user;
    private List<Long> roles;
    private List<Long> permissions;
    private List<Long> queues;
}
