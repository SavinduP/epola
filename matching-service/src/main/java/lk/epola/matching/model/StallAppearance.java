package lk.epola.matching.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "stall_appearances",
        indexes = @Index(name = "ix_appearance_seller_day", columnList = "seller_id, appearance_date"))
public class StallAppearance extends BaseEntity {

    @Column(name = "seller_id", nullable = false, updatable = false)
    private Long sellerId;

    @Column(name = "request_id", nullable = false, updatable = false)
    private Long requestId;

    @Enumerated(EnumType.STRING)
    @Column(name = "match_type", nullable = false, length = 14, updatable = false)
    private MatchType matchType;

    @Column(name = "appearance_date", nullable = false, updatable = false)
    private LocalDate appearanceDate;

    protected StallAppearance() {
    }

    public StallAppearance(Long sellerId, Long requestId, MatchType matchType, LocalDate appearanceDate) {
        this.sellerId = sellerId;
        this.requestId = requestId;
        this.matchType = matchType;
        this.appearanceDate = appearanceDate;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public Long getRequestId() {
        return requestId;
    }

    public MatchType getMatchType() {
        return matchType;
    }

    public LocalDate getAppearanceDate() {
        return appearanceDate;
    }
}
