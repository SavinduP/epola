package lk.epola.listing.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lk.epola.listing.dto.ListingResponse;
import lk.epola.listing.service.StockService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/internal/listings")
@Tag(name = "Internal", description = "Service-to-service calls (not through the gateway)")
public class InternalListingController {

    private final StockService stockService;

    public InternalListingController(StockService stockService) {
        this.stockService = stockService;
    }

    @Operation(summary = "Live offers for produce", description = "Call ③ from matching-service.")
    @GetMapping("/available")
    public List<ListingResponse> available(@RequestParam("produceIds") List<Long> produceIds) {
        return stockService.availableFor(produceIds);
    }

    @Operation(summary = "All of today's listings", description = "Call ④ from price-service (snapshots).")
    @GetMapping("/today")
    public List<ListingResponse> today() {
        return stockService.today();
    }

    @Operation(summary = "A seller's listings today", description = "Call ④ from price-service (seller report).")
    @GetMapping("/seller/{id}")
    public List<ListingResponse> forSeller(@PathVariable("id") Long sellerId) {
        return stockService.todayForSeller(sellerId);
    }
}
