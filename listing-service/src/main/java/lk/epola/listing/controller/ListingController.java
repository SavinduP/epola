package lk.epola.listing.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lk.epola.listing.config.CurrentUser;
import lk.epola.listing.dto.CreateListingRequest;
import lk.epola.listing.dto.ListingResponse;
import lk.epola.listing.dto.UpdateListingRequest;
import lk.epola.listing.service.ListingService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/listings")
@Tag(name = "Listings", description = "Today's produce listings")
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @Operation(summary = "Find produce",
            description = "Today's listings. sort = price (default), stock or updated. "
                    + "availableOnly=false also returns sold-out listings.")
    @GetMapping
    public List<ListingResponse> search(CurrentUser user,
                                        @RequestParam(name = "q", required = false) String q,
                                        @RequestParam(name = "category", required = false) String category,
                                        @RequestParam(name = "produceId", required = false) Long produceId,
                                        @RequestParam(name = "minQty", required = false) Integer minQty,
                                        @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice,
                                        @RequestParam(name = "availableOnly", defaultValue = "true") boolean availableOnly,
                                        @RequestParam(name = "sort", required = false) String sort) {
        return listingService.search(
                new ListingService.Search(q, category, produceId, minQty, maxPrice, availableOnly, sort));
    }

    @Operation(summary = "My listings for today", description = "Sellers only.")
    @GetMapping("/mine")
    public List<ListingResponse> mine(CurrentUser user) {
        return listingService.mine(user.requireSeller().id());
    }

    @Operation(summary = "Listing details")
    @GetMapping("/{id}")
    public ListingResponse byId(CurrentUser user, @PathVariable("id") Long id) {
        return listingService.byId(id);
    }

    @Operation(summary = "Add a listing for today", description = "Sellers only. One listing per produce per day.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ListingResponse create(CurrentUser user, @Valid @RequestBody CreateListingRequest request) {
        return listingService.create(user.requireSeller().id(), request);
    }

    @Operation(summary = "Edit my listing", description = "Price, quantity, minimum order and note.")
    @PutMapping("/{id}")
    public ListingResponse update(CurrentUser user, @PathVariable("id") Long id,
                                  @Valid @RequestBody UpdateListingRequest request) {
        return listingService.update(user.requireSeller().id(), id, request);
    }

    @Operation(summary = "Remove my listing", description = "Only the owner can remove it.")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(CurrentUser user, @PathVariable("id") Long id) {
        listingService.delete(user.requireSeller().id(), id);
    }

    @Operation(summary = "Mark sold out")
    @PatchMapping("/{id}/sold-out")
    public ListingResponse soldOut(CurrentUser user, @PathVariable("id") Long id) {
        return listingService.markSoldOut(user.requireSeller().id(), id);
    }

    @Operation(summary = "Mark available again")
    @PatchMapping("/{id}/available")
    public ListingResponse available(CurrentUser user, @PathVariable("id") Long id) {
        return listingService.markAvailable(user.requireSeller().id(), id);
    }
}
