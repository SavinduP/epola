package lk.epola.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "Please enter your current password")
        String oldPassword,

        @NotBlank(message = "Please enter a new password")
        @Size(min = 8, max = 72, message = "New password must be 8 to 72 characters")
        String newPassword) {
}