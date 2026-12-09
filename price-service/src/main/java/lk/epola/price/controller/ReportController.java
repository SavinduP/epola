package lk.epola.price.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lk.epola.price.config.CurrentUser;
import lk.epola.price.dto.SellerReport;
import lk.epola.price.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "Seller daily report")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @Operation(
            summary = "My report for today",
            description = "Sellers only. Live listings, items to check, times shown in matches, price tips."
    )
    @GetMapping("/seller/today")
    public SellerReport sellerToday(CurrentUser user) {
        return reportService.sellerToday(user.requireSeller().id());
    }
}
