package lk.epola.listing.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateListingRequest(
        @NotNull(message = "Please choose the produce")
        Long produceId,

        @Size(max = 120, message = "Grade or note can be at most 120 characters")
        String gradeNote,

        @NotNull(message = "Please enter the price per kg")
        @DecimalMin(value = "0", inclusive = false, message = "Price must be more than Rs 0")
        @DecimalMax(value = "100000", message = "Price must be Rs 100,000 or less")
        @Digits(integer = 6, fraction = 2, message = "Price can have at most 2 decimal places")
        BigDecimal pricePerKg,

        @NotNull(message = "Please enter the quantity")
        @Min(value = 1, message = "Quantity must be at least 1 kg")
        @Max(value = 100000, message = "Quantity must be 100,000 kg or less")
        Integer qtyKg,

        @NotNull(message = "Please enter the minimum order")
        @Min(value = 1, message = "Minimum order must be at least 1 kg")
        Integer minOrderKg) {
}
