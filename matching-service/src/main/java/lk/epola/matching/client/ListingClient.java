package lk.epola.matching.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/** Call ③: matching-service → listing-service, for live stock and prices of the basket items. */
@FeignClient(name = "listing-service", path = "/internal/listings")
public interface ListingClient {

    @GetMapping("/available")
    List<Offer> available(@RequestParam("produceIds") Collection<Long> produceIds);

    /** The listing fields matching needs; other fields in the answer are ignored. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Offer(Long id, Long sellerId, String sellerName, String stallCode, String locationLabel, Long produceId,
                 String produceName, BigDecimal pricePerKg, int qtyKg, int minOrderKg, LocalDateTime updatedAt) {
    }
}
