package lk.epola.seller.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lk.epola.seller.config.CurrentUser;
import lk.epola.seller.dto.SellerResponse;
import lk.epola.seller.dto.UpdateSellerRequest;
import lk.epola.seller.service.SellerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sellers")
@Tag(name = "Sellers", description = "Farmer and stallholder profiles")
public class SellerController {

    private final SellerService sellerService;

    public SellerController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    @Operation(summary = "My stall profile", description = "Sellers only.")
    @GetMapping("/me")
    public SellerResponse mine(CurrentUser user) {
        return sellerService.mine(user.requireSeller().id());
    }

    @Operation(summary = "Edit my stall profile", description = "Sellers only. The seller type cannot be changed.")
    @PutMapping("/me")
    public SellerResponse updateMine(CurrentUser user, @Valid @RequestBody UpdateSellerRequest request) {
        return sellerService.updateMine(user.requireSeller().id(), request);
    }

    @Operation(summary = "A seller's public profile", description = "{id} is the seller's user id.")
    @GetMapping("/{id}")
    public SellerResponse byId(CurrentUser user, @PathVariable("id") Long id) {
        return sellerService.byId(id);
    }
}