package lk.epola.matching.dto;

import lk.epola.matching.strategy.StockOffer;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One line of an option: what to buy where. {@code listingId} lets the web app link to the listing. */
public record OptionLine(Long listingId, Long sellerId, String sellerName, String stallCode, String locationLabel,
                         Long produceId, String produceName, int kg, BigDecimal pricePerKg, BigDecimal amount,
                         LocalDateTime updatedAt) {

    public static OptionLine of(StockOffer o, int kg) {
        return new OptionLine(o.listingId(), o.sellerId(), o.sellerName(), o.stallCode(), o.locationLabel(),
                o.produceId(), o.produceName(), kg, o.pricePerKg(), o.cost(kg), o.updatedAt());
    }

    /** Stall code, or the seller's name for farmers. */
    public String stop() {
        return stallCode != null ? stallCode : sellerName;
    }
}
