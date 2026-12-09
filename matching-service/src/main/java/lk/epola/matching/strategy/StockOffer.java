package lk.epola.matching.strategy;

import lk.epola.matching.client.ListingClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;


public record StockOffer(Long listingId, Long sellerId, String sellerName, String stallCode, String locationLabel,
                         Long produceId, String produceName, BigDecimal pricePerKg, int qtyKg, int minOrderKg,
                         LocalDateTime updatedAt) {

    public static StockOffer from(ListingClient.Offer o) {
        return new StockOffer(o.id(), o.sellerId(), o.sellerName(), o.stallCode(), o.locationLabel(), o.produceId(),
                o.produceName(), o.pricePerKg(), o.qtyKg(), o.minOrderKg(), o.updatedAt());
    }

    
    public boolean canServe(Basket.Line line) {
        return produceId.equals(line.produceId()) && qtyKg >= line.kg() && line.kg() >= minOrderKg;
    }

    
    public BigDecimal cost(int kg) {
        return pricePerKg.multiply(BigDecimal.valueOf(kg));
    }

   
    public String stop() {
        return stallCode != null ? stallCode : sellerName;
    }
}
