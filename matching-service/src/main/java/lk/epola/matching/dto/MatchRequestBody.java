package lk.epola.matching.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record MatchRequestBody(
        @NotEmpty(message = "Please add at least one item")
        @Size(max = 10, message = "A basket can have at most 10 items")
        List<@Valid Item> items,

        @DecimalMin(value = "0", inclusive = false, message = "Budget must be more than Rs 0")
        BigDecimal budget) {

    public record Item(
            @NotNull(message = "Please choose the produce") Long produceId,
            @NotNull(message = "Please enter the quantity")
            @Min(value = 1, message = "Quantity must be at least 1 kg") Integer kg) {
    }
}
