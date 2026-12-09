package lk.epola.price.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Today's live market price summary and 7-day change for a produce item. */
public record PriceToday(
        Long produceId,
        String produceName,
        BigDecimal avgPrice,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        int sellerCount,
        int totalKg,
        BigDecimal weekChange,
        BigDecimal weekChangePercent,
        String direction,
        LocalDate marketDate
) {
}
