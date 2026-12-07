package lk.epola.matching.strategy;

import java.math.BigDecimal;
import java.util.List;

public record Basket(List<Line> lines, BigDecimal budget) {

    public record Line(Long produceId, int kg) {
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }
}
