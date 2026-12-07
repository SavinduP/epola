package lk.epola.matching.strategy;

import lk.epola.matching.dto.MatchOption;
import lk.epola.matching.dto.OptionLine;
import lk.epola.matching.model.MatchType;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

final class Assignments {

    static final Comparator<StockOffer> CHEAPEST = Comparator.comparing(StockOffer::pricePerKg)
            .thenComparing(Comparator.comparingInt(StockOffer::qtyKg).reversed())
            .thenComparing(StockOffer::stop);

    static final Comparator<OptionLine> WALKING_ORDER = Comparator
            .comparing((OptionLine l) -> l.stallCode() == null)
            .thenComparing(l -> l.stallCode() == null ? "" : l.stallCode())
            .thenComparing(OptionLine::sellerName)
            .thenComparing(OptionLine::produceName);

    private Assignments() {
    }

    static Optional<StockOffer> cheapest(Basket.Line line, Collection<StockOffer> offers, Set<Long> sellerIds) {
        return offers.stream()
                .filter(o -> sellerIds == null || sellerIds.contains(o.sellerId()))
                .filter(o -> o.canServe(line))
                .min(CHEAPEST);
    }

    static Optional<Map<Basket.Line, StockOffer>> assign(Basket basket, Collection<StockOffer> offers,
                                                        Set<Long> sellerIds) {
        Map<Basket.Line, StockOffer> chosen = new LinkedHashMap<>();
        for (Basket.Line line : basket.lines()) {
            Optional<StockOffer> best = cheapest(line, offers, sellerIds);
            if (best.isEmpty()) {
                return Optional.empty();
            }
            chosen.put(line, best.get());
        }
        return Optional.of(chosen);
    }

    static BigDecimal total(Map<Basket.Line, StockOffer> chosen) {
        return chosen.entrySet().stream()
                .map(e -> e.getValue().cost(e.getKey().kg()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    static MatchOption option(MatchType type, Basket basket, Map<Basket.Line, StockOffer> chosen) {
        List<OptionLine> lines = chosen.entrySet().stream()
                .map(e -> OptionLine.of(e.getValue(), e.getKey().kg()))
                .sorted(WALKING_ORDER)
                .toList();
        List<String> route = lines.stream().map(OptionLine::stop).distinct().toList();
        long stalls = chosen.values().stream().map(StockOffer::sellerId).distinct().count();
        return MatchOption.builder(type)
                .lines(lines)
                .route(route)
                .stallCount((int) stalls)
                .total(total(chosen))
                .budget(basket.budget())
                .build();
    }

    static List<Long> sellersWithStock(Basket basket, Collection<StockOffer> offers) {
        return offers.stream()
                .filter(o -> basket.lines().stream().anyMatch(o::canServe))
                .map(StockOffer::sellerId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(java.util.TreeSet::new))
                .stream().toList();
    }
}
