package lk.epola.matching.strategy;

import lk.epola.matching.client.ListingClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One live listing the strategies can buy from. */
public record StockOffer(Long listingId, Long sellerId, String sellerName, String stallCode, String locationLabel,
                         Long produceId, String produceName, BigDecimal pricePerKg, int qtyKg, int minOrderKg,
                         LocalDateTime updatedAt) {

    public static StockOffer from(ListingClient.Offer o) {
        return new StockOffer(o.id(), o.sellerId(), o.sellerName(), o.stallCode(), o.locationLabel(), o.produceId(),
                o.produceName(), o.pricePerKg(), o.qtyKg(), o.minOrderKg(), o.updatedAt());
    }

    /** A stall can serve a line only if it has enough stock and the line meets its minimum order. */
    public boolean canServe(Basket.Line line) {
        return produceId.equals(line.produceId()) && qtyKg >= line.kg() && line.kg() >= minOrderKg;
    }

    /** Price of buying {@code kg} here. */
    public BigDecimal cost(int kg) {
        return pricePerKg.multiply(BigDecimal.valueOf(kg));
    }

    /** What the buyer reads on the route: the stall code, or the seller's name for farmers. */
    public String stop() {
        return stallCode != null ? stallCode : sellerName;
    }
}
