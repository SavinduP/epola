package lk.epola.matching.dto;

import lk.epola.matching.model.MatchType;

import java.math.BigDecimal;
import java.util.List;

/**
 * One way to buy the basket.
 *
 * @param possible         false when this strategy found no way (then {@code reason} says why)
 * @param route            stops in walking order (stall codes, or names for farmers)
 * @param budgetDifference budget − total: positive is under budget, negative over; null with no budget
 * @param withinBudget     null with no budget
 */
public record MatchOption(MatchType type, String label, boolean possible, String reason, BigDecimal total,
                          int stallCount, List<String> route, List<OptionLine> lines, BigDecimal budgetDifference,
                          Boolean withinBudget) {

    public static String labelOf(MatchType type) {
        return switch (type) {
            case LOWEST_TOTAL -> "Lowest total";
            case FEWEST_STALLS -> "Fewest stalls";
            case ONE_STOP -> "One stop";
        };
    }

    public static MatchOption notPossible(MatchType type, String reason) {
        return new MatchOption(type, labelOf(type), false, reason, null, 0, List.of(), List.of(), null, null);
    }

    /** Builder pattern: strategies set the parts they know; budget maths is done once in {@link Builder#build()}. */
    public static Builder builder(MatchType type) {
        return new Builder(type);
    }

    public static final class Builder {
        private final MatchType type;
        private BigDecimal total = BigDecimal.ZERO;
        private int stallCount;
        private List<String> route = List.of();
        private List<OptionLine> lines = List.of();
        private BigDecimal budget;

        private Builder(MatchType type) {
            this.type = type;
        }

        public Builder total(BigDecimal total) {
            this.total = total;
            return this;
        }

        public Builder stallCount(int stallCount) {
            this.stallCount = stallCount;
            return this;
        }

        public Builder route(List<String> route) {
            this.route = List.copyOf(route);
            return this;
        }

        public Builder lines(List<OptionLine> lines) {
            this.lines = List.copyOf(lines);
            return this;
        }

        public Builder budget(BigDecimal budget) {
            this.budget = budget;
            return this;
        }

        public MatchOption build() {
            BigDecimal difference = budget == null ? null : budget.subtract(total);
            Boolean within = budget == null ? null : total.compareTo(budget) <= 0;
            return new MatchOption(type, labelOf(type), true, null, total, stallCount, route, lines, difference,
                    within);
        }
    }
}
