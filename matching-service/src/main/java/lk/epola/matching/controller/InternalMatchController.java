package lk.epola.matching.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lk.epola.matching.dto.AppearanceCount;
import lk.epola.matching.service.MatchingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;


@RestController
@RequestMapping("/internal/match")
@Tag(name = "Internal", description = "Service-to-service calls (not through the gateway)")
public class InternalMatchController {

    private final MatchingService matchingService;

    public InternalMatchController(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @Operation(summary = "Times a seller was shown in options", description = "Call ⑤ from price-service. Date defaults to today.")
    @GetMapping("/appearances")
    public AppearanceCount appearances(@RequestParam("sellerId") Long sellerId,
                                       @RequestParam(name = "date", required = false)
                                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return matchingService.appearances(sellerId, date != null ? date : LocalDate.now());
    }
}
