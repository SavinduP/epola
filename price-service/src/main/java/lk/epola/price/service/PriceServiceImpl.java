package lk.epola.price.service;

import lk.epola.price.client.ListingClient;
import lk.epola.price.dto.PriceToday;
import lk.epola.price.dto.TrendResponse;
import lk.epola.price.exception.ApiException;
import lk.epola.price.model.DailyPrice;
import lk.epola.price.repository.DailyPriceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Aggregates live listings and stored history into daily price summaries and trends. */
@Service
@Transactional(readOnly = true)
public class PriceServiceImpl implements PriceService {

    private static final int WEEK_BACK = 6;

    private final DailyPriceRepository prices;
    private final ListingClient listingClient;

    public PriceServiceImpl(DailyPriceRepository prices, ListingClient listingClient) {
        this.prices = prices;
        this.listingClient = listingClient;
    }

    @Override
    public List<PriceToday> today() {
        LocalDate today = LocalDate.now();
        Map<Long, BigDecimal> weekAgo = prices.findByMarketDate(today.minusDays(WEEK_BACK)).stream()
                .collect(Collectors.toMap(DailyPrice::getProduceId, DailyPrice::getAvgPrice));

        return listingClient.today().stream()
                .filter(ListingClient.ListingView::isAvailable)
                .collect(Collectors.groupingBy(ListingClient.ListingView::produceId))
                .values().stream()
                .map(group -> summarise(group, weekAgo.get(group.get(0).produceId()), today))
                .sorted(Comparator.comparing(PriceToday::produceName))
                .toList();
    }

    @Override
    public TrendResponse trend(Long produceId, int days) {
        if (days < 1 || days > 30) {
            throw ApiException.field("days", "Days must be between 1 and 30");
        }
        LocalDate today = LocalDate.now();
        List<DailyPrice> history = prices.findByProduceIdAndMarketDateBetweenOrderByMarketDateAsc(
                produceId, today.minusDays(days - 1L), today.minusDays(1));

        List<TrendResponse.Point> points = new ArrayList<>();
        String name = null;
        for (DailyPrice record : history) {
            points.add(new TrendResponse.Point(
                    record.getMarketDate(), record.getAvgPrice(), record.getMinPrice(), record.getMaxPrice()));
            name = record.getProduceName();
        }
        for (PriceToday current : today()) {
            if (current.produceId().equals(produceId)) {
                points.add(new TrendResponse.Point(today, current.avgPrice(), current.minPrice(), current.maxPrice()));
                name = current.produceName();
            }
        }
        if (points.isEmpty()) {
            throw ApiException.notFound("No prices found for this produce in the last " + days + " days");
        }
        return new TrendResponse(produceId, name, days, points);
    }

    @Override
    public Map<Long, BigDecimal> todayAverages() {
        return today().stream().collect(Collectors.toMap(PriceToday::produceId, PriceToday::avgPrice));
    }

    private static PriceToday summarise(List<ListingClient.ListingView> group, BigDecimal weekAgoAvg, LocalDate date) {
        List<BigDecimal> each = group.stream().map(ListingClient.ListingView::pricePerKg).toList();
        BigDecimal avg = each.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(each.size()), 2, RoundingMode.HALF_UP);
        BigDecimal min = each.stream().min(Comparator.naturalOrder()).orElseThrow();
        BigDecimal max = each.stream().max(Comparator.naturalOrder()).orElseThrow();
        int sellers = (int) group.stream().map(ListingClient.ListingView::sellerId).distinct().count();
        int totalKg = group.stream().mapToInt(ListingClient.ListingView::qtyKg).sum();

        BigDecimal change = weekAgoAvg == null ? null : avg.subtract(weekAgoAvg);
        BigDecimal percent = change == null || weekAgoAvg.signum() == 0 ? null
                : change.multiply(BigDecimal.valueOf(100)).divide(weekAgoAvg, 1, RoundingMode.HALF_UP);
        String direction = change == null ? null : switch (change.signum()) {
            case 1 -> "up";
            case -1 -> "down";
            default -> "same";
        };
        return new PriceToday(group.get(0).produceId(), group.get(0).produceName(), avg, min, max, sellers, totalKg,
                change, percent, direction, date);
    }
}
