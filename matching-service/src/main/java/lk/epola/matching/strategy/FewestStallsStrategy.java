package lk.epola.matching.strategy;

import lk.epola.matching.dto.MatchOption;
import lk.epola.matching.model.MatchType;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
@Order(2)
public class FewestStallsStrategy implements MatchStrategy {

    private static final int MAX_EXACT_GROUP = 3;

    @Override
    public MatchType type() {
        return MatchType.FEWEST_STALLS;
    }

    @Override
    public MatchOption find(Basket basket, List<StockOffer> offers) {
        if (basket.isEmpty()) {
            return MatchOption.notPossible(type(), "None of these items are available today");
        }
        List<Long> sellers = Assignments.sellersWithStock(basket, offers);
        for (int k = 1; k <= Math.min(MAX_EXACT_GROUP, sellers.size()); k++) {
            Optional<Map<Basket.Line, StockOffer>> best = bestGroupOfSize(k, sellers, basket, offers);
            if (best.isPresent()) {
                return Assignments.option(type(), basket, best.get());
            }
        }
        return greedy(basket, offers, sellers)
                .map(chosen -> Assignments.option(type(), basket, chosen))
                .orElseGet(() -> MatchOption.notPossible(type(), "Some items are not available today"));
    }

    
    private Optional<Map<Basket.Line, StockOffer>> bestGroupOfSize(int k, List<Long> sellers, Basket basket,
                                                                  List<StockOffer> offers) {
        Map<Basket.Line, StockOffer> best = null;
        BigDecimal bestTotal = null;
        for (Set<Long> group : groups(sellers, k)) {
            Optional<Map<Basket.Line, StockOffer>> chosen = Assignments.assign(basket, offers, group);
            if (chosen.isPresent()) {
                BigDecimal total = Assignments.total(chosen.get());
                if (bestTotal == null || total.compareTo(bestTotal) < 0) {
                    best = chosen.get();
                    bestTotal = total;
                }
            }
        }
        return Optional.ofNullable(best);
    }

    
    static List<Set<Long>> groups(List<Long> sellers, int k) {
        List<Set<Long>> out = new ArrayList<>();
        collect(sellers, k, 0, new ArrayList<>(), out);
        return out;
    }

    private static void collect(List<Long> sellers, int k, int start, List<Long> current, List<Set<Long>> out) {
        if (current.size() == k) {
            out.add(Set.copyOf(current));
            return;
        }
        for (int i = start; i < sellers.size(); i++) {
            current.add(sellers.get(i));
            collect(sellers, k, i + 1, current, out);
            current.remove(current.size() - 1);
        }
    }

    
    private Optional<Map<Basket.Line, StockOffer>> greedy(Basket basket, List<StockOffer> offers, List<Long> sellers) {
        Set<Long> chosen = new HashSet<>();
        Set<Basket.Line> missing = new HashSet<>(basket.lines());
        while (!missing.isEmpty()) {
            Long bestSeller = null;
            long bestCovered = 0;
            for (Long seller : sellers) {
                if (chosen.contains(seller)) {
                    continue;
                }
                long covered = missing.stream()
                        .filter(line -> Assignments.cheapest(line, offers, Set.of(seller)).isPresent())
                        .count();
                if (covered > bestCovered) {
                    bestSeller = seller;
                    bestCovered = covered;
                }
            }
            if (bestSeller == null) {
                return Optional.empty();
            }
            chosen.add(bestSeller);
            Long added = bestSeller;
            missing.removeIf(line -> Assignments.cheapest(line, offers, Set.of(added)).isPresent());
        }
        return Assignments.assign(basket, offers, chosen);
    }
}
