package lk.epola.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** The details a user can edit. The role cannot change, and the password has its own request. */
public record UpdateMeRequest(
        @NotBlank(message = "Please enter your full name")
        @Size(max = 100, message = "Full name can be at most 100 characters")
        String fullName,

        @NotBlank(message = "Please enter your email")
        @Email(message = "Please enter a valid email address")
        @Size(max = 120, message = "Email can be at most 120 characters")
        String email,

        @NotBlank(message = "Please enter your phone number")
        @Pattern(regexp = "07\\d{8}", message = "Phone number must look like 07XXXXXXXX")
        String phone,

        @Size(max = 120, message = "Business name can be at most 120 characters")
        String businessName) {
}