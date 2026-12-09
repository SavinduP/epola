package lk.epola.price.service;

import lk.epola.price.dto.PriceToday;
import lk.epola.price.dto.TrendResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Service contract for live daily market prices and historical price trends. */
public interface PriceService {

    /** Computes today's price summary per produce from available listings. */
    List<PriceToday> today();

    /** Returns daily price points for the given produce over the last {@code days} days (1-30). */
    TrendResponse trend(Long produceId, int days);

    /** Returns a map of produce id to today's average price. */
    Map<Long, BigDecimal> todayAverages();
}
