package lk.epola.seller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Sent by user-service when a farmer or stallholder signs up. */
public record CreateSellerRequest(
        @NotNull Long userId,

        @NotNull(message = "Please choose Farmer or Stallholder")
        @Pattern(regexp = "FARMER|STALLHOLDER", message = "Seller type must be FARMER or STALLHOLDER")
        String type,

        @NotBlank @Size(max = 100) String displayName,

        @NotBlank @Pattern(regexp = "07\\d{8}", message = "Phone must look like 07XXXXXXXX") String phone,

        @Pattern(regexp = "[A-Za-z]-\\d{1,2}", message = "Stall number must look like B-12") String stallCode,

        @Pattern(regexp = "[A-Da-d]", message = "Zone must be A, B, C or D") String zone,

        @Size(max = 80) String farmLocation,

        @Size(max = 40) String farmSize) {
}