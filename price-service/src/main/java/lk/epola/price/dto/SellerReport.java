package lk.epola.price.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * The seller dashboard for today, built from listing- and matching-service.
 * A part whose service is down is null and explained in {@code warnings}.
 */
public record SellerReport(Long sellerId, LocalDate date, Integer liveListings, Integer soldOut,
                           Long shownInMatchesToday, List<Line> listings, List<String> tips, List<String> warnings) {

    /** One of the seller's listings compared with today's market average. */
    public record Line(Long listingId, Long produceId, String produceName, BigDecimal pricePerKg, int qtyKg,
                       String status, BigDecimal marketAvg, BigDecimal diffFromAvg) {
    }
}
