package lk.epola.price.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Daily price history series (oldest first) for a produce item. */
public record TrendResponse(
        Long produceId,
        String produceName,
        int days,
        List<Point> points
) {

    public record Point(LocalDate date, BigDecimal avgPrice, BigDecimal minPrice, BigDecimal maxPrice) {
    }
}
