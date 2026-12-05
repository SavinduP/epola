package lk.epola.matching.strategy;

import lk.epola.matching.dto.MatchOption;
import lk.epola.matching.model.MatchType;

import java.util.List;

public interface MatchStrategy {

    MatchType type();

    MatchOption find(Basket basket, List<StockOffer> offers);
}
