package lk.epola.price.service;

import lk.epola.price.client.ListingClient;
import lk.epola.price.client.MatchingClient;
import lk.epola.price.dto.SellerReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Generates the seller's daily report from listing-service and matching-service.
 * Downstream failures are captured as warnings so partial data can still be returned.
 */
@Service
public class ReportServiceImpl implements ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportServiceImpl.class);

    private final ListingClient listingClient;
    private final MatchingClient matchingClient;
    private final PriceService priceService;
    private final BigDecimal tipFactor;

    public ReportServiceImpl(
            ListingClient listingClient,
            MatchingClient matchingClient,
            PriceService priceService,
            @Value("${epola.price.tip-above-percent:5}") int tipAbovePercent
    ) {
        this.listingClient = listingClient;
        this.matchingClient = matchingClient;
        this.priceService = priceService;
        this.tipFactor = BigDecimal.ONE.add(BigDecimal.valueOf(tipAbovePercent).movePointLeft(2));
    }

    @Override
    public SellerReport sellerToday(Long sellerId) {
        List<String> warnings = new ArrayList<>();

        List<ListingClient.ListingView> listings = null;
        try {
            listings = listingClient.forSeller(sellerId);
        } catch (RuntimeException e) {
            log.warn("Seller report: listing-service failed: {}", e.getMessage());
            warnings.add("Your listings are unavailable right now");
        }

        Long shownInMatches = null;
        try {
            shownInMatches = matchingClient.appearances(sellerId).count();
        } catch (RuntimeException e) {
            log.warn("Seller report: matching-service failed: {}", e.getMessage());
            warnings.add("Match data is unavailable right now");
        }

        List<SellerReport.Line> lines = null;
        List<String> tips = new ArrayList<>();
        if (listings != null) {
            Map<Long, BigDecimal> averages = averages();
            lines = new ArrayList<>();
            for (ListingClient.ListingView listing : listings) {
                BigDecimal avg = averages.get(listing.produceId());
                BigDecimal diff = avg == null ? null
                        : listing.pricePerKg().subtract(avg).setScale(2, RoundingMode.HALF_UP);
                lines.add(new SellerReport.Line(
                        listing.id(),
                        listing.produceId(),
                        listing.produceName(),
                        listing.pricePerKg(),
                        listing.qtyKg(),
                        listing.status(),
                        avg,
                        diff
                ));
                if (listing.isAvailable() && avg != null
                        && listing.pricePerKg().compareTo(avg.multiply(tipFactor)) > 0) {
                    tips.add("Your " + listing.produceName().toLowerCase(Locale.ROOT) + " is Rs "
                            + diff.setScale(0, RoundingMode.HALF_UP).toPlainString()
                            + " above today's average. Buyers looking for the lowest total may skip you.");
                }
            }
            lines.sort(Comparator.comparing(SellerReport.Line::produceName));
        }

        return new SellerReport(
                sellerId,
                LocalDate.now(),
                listings == null ? null : countStatus(listings, "AVAILABLE"),
                listings == null ? null : countStatus(listings, "SOLD_OUT"),
                shownInMatches,
                lines,
                tips,
                warnings
        );
    }

    private Map<Long, BigDecimal> averages() {
        try {
            return priceService.todayAverages();
        } catch (RuntimeException e) {
            log.warn("Seller report: no market averages: {}", e.getMessage());
            return Map.of();
        }
    }

    private static int countStatus(List<ListingClient.ListingView> listings, String status) {
        return (int) listings.stream().filter(l -> status.equals(l.status())).count();
    }
}
