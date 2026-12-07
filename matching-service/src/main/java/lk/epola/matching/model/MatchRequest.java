package lk.epola.matching.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Table(name = "match_requests")
public class MatchRequest extends BaseEntity {

    @Column(name = "buyer_id", nullable = false, updatable = false)
    private Long buyerId;

    @Column(precision = 12, scale = 2)
    private BigDecimal budget;

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<MatchRequestItem> items = new ArrayList<>();

    protected MatchRequest() {
    }

    public MatchRequest(Long buyerId, BigDecimal budget) {
        this.buyerId = buyerId;
        this.budget = budget;
    }

    public void addItem(Long produceId, int kg) {
        items.add(new MatchRequestItem(this, produceId, kg));
    }

    public Long getBuyerId() {
        return buyerId;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public List<MatchRequestItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
