package lk.epola.price.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Daily seller report combining listing-service and matching-service data. */
public record SellerReport(
        Long sellerId,
        LocalDate date,
        Integer liveListings,
        Integer soldOut,
        Long shownInMatchesToday,
        List<Line> listings,
        List<String> tips,
        List<String> warnings
) {

    /** Individual seller listing compared against today's market average. */
    public record Line(
            Long listingId,
            Long produceId,
            String produceName,
            BigDecimal pricePerKg,
            int qtyKg,
            String status,
            BigDecimal marketAvg,
            BigDecimal diffFromAvg
    ) {
    }
}
