package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolePermissionsQueuesRequestDto {
    private Long id;
    @NotBlank(message = "Name cannot be blank!")
    private String name;
    @NotBlank(message = "Description cannot be blank!")
    private String description;
    private List<Long> permissions;
    private List<Long> queues;
}
