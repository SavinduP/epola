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
 * Builds the seller dashboard. Calls ④ (listing-service) and ⑤ (matching-service)
 * one after the other; if one fails, that part is left empty with a warning
 * instead of failing the whole report.
 */
@Service
public class ReportServiceImpl implements ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportServiceImpl.class);

    private final ListingClient listingClient;
    private final MatchingClient matchingClient;
    private final PriceService priceService;
    private final BigDecimal tipFactor;

    public ReportServiceImpl(ListingClient listingClient, MatchingClient matchingClient, PriceService priceService,
                             @Value("${epola.price.tip-above-percent:5}") int tipAbovePercent) {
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
            for (ListingClient.ListingView l : listings) {
                BigDecimal avg = averages.get(l.produceId());
                BigDecimal diff = avg == null ? null : l.pricePerKg().subtract(avg).setScale(2, RoundingMode.HALF_UP);
                lines.add(new SellerReport.Line(l.id(), l.produceId(), l.produceName(), l.pricePerKg(), l.qtyKg(),
                        l.status(), avg, diff));
                if (l.isAvailable() && avg != null && l.pricePerKg().compareTo(avg.multiply(tipFactor)) > 0) {
                    tips.add("Your " + l.produceName().toLowerCase(Locale.ROOT) + " is Rs "
                            + diff.setScale(0, RoundingMode.HALF_UP).toPlainString()
                            + " above today's average. Buyers looking for the lowest total may skip you.");
                }
            }
            lines.sort(Comparator.comparing(SellerReport.Line::produceName));
        }

        return new SellerReport(sellerId, LocalDate.now(),
                listings == null ? null : count(listings, "AVAILABLE"),
                listings == null ? null : count(listings, "SOLD_OUT"),
                shownInMatches, lines, tips, warnings);
    }

    /** Today's market averages, or none if they can't be worked out right now. */
    private Map<Long, BigDecimal> averages() {
        try {
            return priceService.todayAverages();
        } catch (RuntimeException e) {
            log.warn("Seller report: no market averages: {}", e.getMessage());
            return Map.of();
        }
    }

    private static int count(List<ListingClient.ListingView> listings, String status) {
        return (int) listings.stream().filter(l -> status.equals(l.status())).count();
    }
}
