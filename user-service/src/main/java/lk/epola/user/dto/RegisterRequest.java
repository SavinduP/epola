package lk.epola.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lk.epola.user.model.Role;

public record RegisterRequest(
        @NotNull Role role,
        @NotBlank String fullName,
        @NotBlank @Email String email,
        @NotBlank String phone,
        @NotBlank @Size(min = 8) String password,
        String businessName) {
}