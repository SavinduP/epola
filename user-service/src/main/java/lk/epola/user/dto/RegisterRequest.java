package lk.epola.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lk.epola.user.model.Role;

public record RegisterRequest(
        @NotNull(message = "Please choose buyer or seller")
        Role role,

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

        @NotBlank(message = "Please enter a password")
        @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters")
        String password,

        @Size(max = 120, message = "Business name can be at most 120 characters")
        String businessName,

        // Seller fields: all optional here, because buyers do not send them.
        @Pattern(regexp = "FARMER|STALLHOLDER", message = "Seller type must be FARMER or STALLHOLDER")
        String sellerType,

        @Pattern(regexp = "[A-Za-z]-\\d{1,2}", message = "Stall code must look like B-12")
        String stallCode,

        @Pattern(regexp = "[A-Da-d]", message = "Zone must be A, B, C or D")
        String zone,

        @Size(max = 80, message = "Farm location can be at most 80 characters")
        String farmLocation,

        @Size(max = 40, message = "Farm size can be at most 40 characters")
        String farmSize) {
}