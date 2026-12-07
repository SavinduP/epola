package lk.epola.listing.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "seller-service", path = "/internal/sellers")
public interface SellerClient {

    @GetMapping("/{id}")
    SellerSummary summary(@PathVariable("id") Long sellerId);

    record SellerSummary(Long id, String displayName, String type, String stallCode, String locationLabel,
                         String phone) {
    }
}
