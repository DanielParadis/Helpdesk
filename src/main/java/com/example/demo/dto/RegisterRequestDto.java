package com.example.demo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequestDto {
    @NotBlank(message = "Name cannot be blank.")
    private String name;
    @NotBlank(message = "Email cannot be blank.")
    @Email
    private String email;
    @NotBlank(message = "Password cannot be blank.")
    private String password;
    @NotBlank(message = "Verification Password cannot be blank.")
    private String verification;
}
