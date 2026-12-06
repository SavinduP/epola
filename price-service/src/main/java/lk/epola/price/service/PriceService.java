package lk.epola.price.service;

import lk.epola.price.dto.PriceToday;
import lk.epola.price.dto.TrendResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Daily market prices worked out from the listings (decision D3). */
public interface PriceService {

    /**
     * Today's prices, worked out now from the available listings: per produce the
     * average, lowest and highest price, seller count and stock, with the 7-day change.
     * Sorted by produce name.
     */
    List<PriceToday> today();

    /** Daily prices for the last {@code days} days (1–30), oldest first; today's point is live. */
    TrendResponse trend(Long produceId, int days);

    /** produce id → today's average price, for comparing a seller's prices. */
    Map<Long, BigDecimal> todayAverages();
}
