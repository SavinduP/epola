package lk.epola.matching.dto;

import lk.epola.matching.model.MatchRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record LastBasketResponse(Long requestId, List<Item> items, BigDecimal budget, LocalDateTime createdAt) {

    public record Item(Long produceId, int kg) {
    }

    public static LastBasketResponse from(MatchRequest r) {
        return new LastBasketResponse(r.getId(),
                r.getItems().stream().map(i -> new Item(i.getProduceId(), i.getKg())).toList(),
                r.getBudget(), r.getCreatedAt());
    }
}
