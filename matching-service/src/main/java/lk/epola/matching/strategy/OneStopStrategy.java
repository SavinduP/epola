package lk.epola.matching.strategy;

import lk.epola.matching.dto.MatchOption;
import lk.epola.matching.model.MatchType;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Component
@Order(3)
public class OneStopStrategy implements MatchStrategy {

    @Override
    public MatchType type() {
        return MatchType.ONE_STOP;
    }

    @Override
    public MatchOption find(Basket basket, List<StockOffer> offers) {
        if (basket.isEmpty()) {
            return MatchOption.notPossible(type(), "None of these items are available today");
        }
        return Assignments.sellersWithStock(basket, offers).stream()
                .map(seller -> Assignments.assign(basket, offers, Set.of(seller)))
                .flatMap(Optional::stream)
                .min(Comparator.comparing((Map<Basket.Line, StockOffer> chosen) -> Assignments.total(chosen))
                        .thenComparing(chosen -> chosen.values().iterator().next().stop()))
                .map(chosen -> Assignments.option(type(), basket, chosen))
                .orElseGet(() -> MatchOption.notPossible(type(), "No single stall has everything today"));
    }
}
