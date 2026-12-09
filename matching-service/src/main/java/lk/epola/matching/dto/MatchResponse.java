package lk.epola.matching.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Answer to "Find best options": the three options in the order Lowest total,
 * Fewest stalls, One stop, plus basket lines no stall can supply today.
 *
 * @param stallsConsidered 
 */
public record MatchResponse(Long requestId, List<MatchOption> options, List<UnavailableItem> unavailable,
                            BigDecimal budget, int stallsConsidered, LocalDateTime generatedAt) {

    public record UnavailableItem(Long produceId, String produceName, int kg, String reason) {
    }
}
