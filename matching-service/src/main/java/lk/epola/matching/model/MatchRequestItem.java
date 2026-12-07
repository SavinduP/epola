package lk.epola.matching.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "match_request_items")
public class MatchRequestItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", nullable = false, updatable = false)
    private MatchRequest request;

    @Column(name = "produce_id", nullable = false, updatable = false)
    private Long produceId;

    @Column(nullable = false, updatable = false)
    private int kg;

    protected MatchRequestItem() {
    }

    MatchRequestItem(MatchRequest request, Long produceId, int kg) {
        this.request = request;
        this.produceId = produceId;
        this.kg = kg;
    }

    public Long getProduceId() {
        return produceId;
    }

    public int getKg() {
        return kg;
    }
}
