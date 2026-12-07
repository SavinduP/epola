package lk.epola.seller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Changes to the seller's own profile. The seller type cannot be changed. */
public record UpdateSellerRequest(
        @NotBlank(message = "Please enter the name buyers will see")
        @Size(max = 100, message = "Name can be at most 100 characters")
        String displayName,

        @NotBlank(message = "Please enter a phone number")
        @Pattern(regexp = "07\\d{8}", message = "Phone must look like 07XXXXXXXX")
        String phone,

        @Size(max = 500, message = "About can be at most 500 characters")
        String about,

        @Pattern(regexp = "[A-Za-z]-\\d{1,2}", message = "Stall number must look like B-12")
        String stallCode,

        @Pattern(regexp = "[A-Da-d]", message = "Zone must be A, B, C or D")
        String zone,

        @Size(max = 80, message = "Farm location can be at most 80 characters")
        String farmLocation,

        @Size(max = 40, message = "Farm size can be at most 40 characters")
        String farmSize) {
}