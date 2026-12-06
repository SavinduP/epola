package lk.epola.price.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Today's market price for one produce.
 *
 * @param weekChange  today's average − the average 6 days earlier (null without history)
 * @param direction   "up", "down" or "same", so colour is never the only signal
 * @param marketDate  today
 */
public record PriceToday(Long produceId, String produceName, BigDecimal avgPrice, BigDecimal minPrice,
                         BigDecimal maxPrice, int sellerCount, int totalKg, BigDecimal weekChange,
                         BigDecimal weekChangePercent, String direction, LocalDate marketDate) {
}
