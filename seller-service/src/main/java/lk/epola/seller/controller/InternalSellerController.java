package lk.epola.seller.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lk.epola.seller.dto.CreateSellerRequest;
import lk.epola.seller.dto.SellerSummary;
import lk.epola.seller.service.SellerService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Called by other services only. The gateway does not route /internal/**. */
@RestController
@RequestMapping("/internal/sellers")
@Tag(name = "Internal", description = "Service-to-service calls (not through the gateway)")
public class InternalSellerController {

    private final SellerService sellerService;

    public InternalSellerController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    @Operation(summary = "Create a seller profile", description = "Called by user-service during seller sign-up.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SellerSummary create(@Valid @RequestBody CreateSellerRequest request) {
        return sellerService.create(request);
    }

    @Operation(summary = "Seller summary", description = "Called by listing-service when a listing is created.")
    @GetMapping("/{id}")
    public SellerSummary summary(@PathVariable("id") Long id) {
        return sellerService.summary(id);
    }
}