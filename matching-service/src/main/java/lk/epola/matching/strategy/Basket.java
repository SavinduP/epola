package lk.epola.matching.strategy;

import java.math.BigDecimal;
import java.util.List;

/**
 * What the buyer wants: one line per produce (decision D2: each line is
 * bought from a single stall). Only lines some stall can serve reach the
 * strategies; the rest are reported as unavailable.
 */
public record Basket(List<Line> lines, BigDecimal budget) {

    public record Line(Long produceId, int kg) {
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }
}
