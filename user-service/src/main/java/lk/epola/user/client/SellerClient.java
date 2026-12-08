package lk.epola.user.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Calls seller-service (found through Eureka) to create a seller profile when a
 * farmer or stallholder signs up. Only services call /internal, never the web app.
 */
@FeignClient(name = "seller-service", path = "/internal/sellers")
public interface SellerClient {

    @PostMapping
    void create(@RequestBody NewSeller seller);

    /** The fields seller-service expects, matching its CreateSellerRequest. */
    record NewSeller(
            Long userId,
            String type,
            String displayName,
            String phone,
            String stallCode,
            String zone,
            String farmLocation,
            String farmSize) {
    }
}