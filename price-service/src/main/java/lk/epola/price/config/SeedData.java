package lk.epola.price.config;

import lk.epola.price.model.DailyPrice;
import lk.epola.price.repository.DailyPriceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Seeds 7 days of historical daily prices prior to today so trend charts have data
 * on startup. Missing days are backfilled idempotently on every run.
 */
@Component
public class SeedData implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedData.class);
    private static final int HISTORY_DAYS = 7;

    private record Seed(String name, double base, double weeklyTrendPercent) {
    }

    // Order matches listing-service produce IDs 1..15.
    private static final List<Seed> CATALOG = List.of(
            new Seed("Tomato", 190, -8),
            new Seed("Carrot", 242, 10),
            new Seed("Beans", 315, 5),
            new Seed("Pumpkin", 93, -3),
            new Seed("Cabbage", 118, 2),
            new Seed("Big onion", 208, 6),
            new Seed("Green chilli", 375, -12),
            new Seed("Potato", 255, 4),
            new Seed("Leeks", 225, 0),
            new Seed("Brinjal", 170, -5),
            new Seed("Okra", 200, 3),
            new Seed("Cucumber", 110, -2),
            new Seed("Banana", 140, 1),
            new Seed("Papaya", 148, -4),
            new Seed("Lime", 420, 15));

    private final DailyPriceRepository prices;

    public SeedData(DailyPriceRepository prices) {
        this.prices = prices;
    }

    @Override
    public void run(String... args) {
        LocalDate today = LocalDate.now();
        int added = 0;
        for (int i = 0; i < CATALOG.size(); i++) {
            long produceId = i + 1;
            Seed seed = CATALOG.get(i);
            for (int daysAgo = 1; daysAgo <= HISTORY_DAYS; daysAgo++) {
                LocalDate day = today.minusDays(daysAgo);
                if (prices.existsByProduceIdAndMarketDate(produceId, day)) {
                    continue;
                }
                long wiggle = (produceId * 7 + daysAgo * 3) % 5 - 2;
                long avg = Math.round(seed.base() * (1 - seed.weeklyTrendPercent() / 100 * daysAgo / 6.0)) + wiggle;
                long min = avg - (5 + produceId % 4 * 3);
                long max = avg + (8 + produceId % 3 * 4);
                int sellers = (int) (2 + (produceId + daysAgo) % 4);
                int totalKg = (int) (150 + (produceId * 37 + daysAgo * 11) % 300);

                DailyPrice row = new DailyPrice(produceId, seed.name(), day);
                row.update(BigDecimal.valueOf(avg), BigDecimal.valueOf(min), BigDecimal.valueOf(max), sellers, totalKg);
                prices.save(row);
                added++;
            }
        }
        if (added > 0) {
            log.info("Seeded {} days of price history ({} rows)", HISTORY_DAYS, added);
        }
    }
}
