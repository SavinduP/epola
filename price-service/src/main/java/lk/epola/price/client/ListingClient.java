package lk.epola.price.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;
import java.util.List;

/** Feign client for internal listing-service endpoints. */
@FeignClient(name = "listing-service", path = "/internal/listings")
public interface ListingClient {

    @GetMapping("/today")
    List<ListingView> today();

    @GetMapping("/seller/{id}")
    List<ListingView> forSeller(@PathVariable("id") Long sellerId);

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ListingView(
            Long id,
            Long sellerId,
            String sellerName,
            String stallCode,
            Long produceId,
            String produceName,
            BigDecimal pricePerKg,
            int qtyKg,
            int minOrderKg,
            String status
    ) {

        public boolean isAvailable() {
            return "AVAILABLE".equals(status);
        }
    }
}
