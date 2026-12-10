package lk.epola.matching.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lk.epola.matching.config.CurrentUser;
import lk.epola.matching.dto.LastBasketResponse;
import lk.epola.matching.dto.MatchRequestBody;
import lk.epola.matching.dto.MatchResponse;
import lk.epola.matching.service.MatchingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/match")
@Tag(name = "Matching", description = "Basket → three ways to buy it")
public class MatchController {

    private final MatchingService matchingService;

    public MatchController(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @Operation(summary = "Find best options",
            description = "Buyers only. Body {items:[{produceId, kg}], budget?} → Lowest total, Fewest stalls, One stop.")
    @PostMapping
    public MatchResponse match(CurrentUser user, @Valid @RequestBody MatchRequestBody body) {
        return matchingService.match(user.requireBuyer().id(), body);
    }

    @Operation(summary = "My last basket", description = "For \"Repeat last basket\". 404 if there is none.")
    @GetMapping("/last")
    public LastBasketResponse last(CurrentUser user) {
        return matchingService.last(user.requireBuyer().id());
    }
}
