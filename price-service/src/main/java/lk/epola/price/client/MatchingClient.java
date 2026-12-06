package lk.epola.price.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

/** Call ⑤: price-service → matching-service, for "Shown in matches today". */
@FeignClient(name = "matching-service", path = "/internal/match")
public interface MatchingClient {

    @GetMapping("/appearances")
    AppearanceCount appearances(@RequestParam("sellerId") Long sellerId);

    @JsonIgnoreProperties(ignoreUnknown = true)
    record AppearanceCount(Long sellerId, LocalDate date, long count) {
    }
}
