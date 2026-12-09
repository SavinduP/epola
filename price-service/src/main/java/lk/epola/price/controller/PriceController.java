package lk.epola.price.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lk.epola.price.config.CurrentUser;
import lk.epola.price.dto.PriceToday;
import lk.epola.price.dto.TrendResponse;
import lk.epola.price.service.PriceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/prices")
@Tag(name = "Prices", description = "Daily market prices and trends")
public class PriceController {

    private final PriceService priceService;

    public PriceController(PriceService priceService) {
        this.priceService = priceService;
    }

    @Operation(
            summary = "Today's prices",
            description = "Average, low and high per produce from the live listings, with the 7-day change."
    )
    @GetMapping("/today")
    public List<PriceToday> today(CurrentUser user) {
        return priceService.today();
    }

    @Operation(
            summary = "Price trend",
            description = "Daily average, low and high for the last {days} days (1-30)."
    )
    @GetMapping("/{produceId}/trend")
    public TrendResponse trend(
            CurrentUser user,
            @PathVariable("produceId") Long produceId,
            @RequestParam(name = "days", defaultValue = "7") int days
    ) {
        return priceService.trend(produceId, days);
    }
}
