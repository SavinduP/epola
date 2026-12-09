package lk.epola.matching.strategy;

import lk.epola.matching.dto.MatchOption;
import lk.epola.matching.model.MatchType;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(1)
public class LowestTotalStrategy implements MatchStrategy {

    @Override
    public MatchType type() {
        return MatchType.LOWEST_TOTAL;
    }

    @Override
    public MatchOption find(Basket basket, List<StockOffer> offers) {
        if (basket.isEmpty()) {
            return MatchOption.notPossible(type(), "None of these items are available today");
        }
        return Assignments.assign(basket, offers, null)
                .map(chosen -> Assignments.option(type(), basket, chosen))
                .orElseGet(() -> MatchOption.notPossible(type(), "Some items are not available today"));
    }
}
