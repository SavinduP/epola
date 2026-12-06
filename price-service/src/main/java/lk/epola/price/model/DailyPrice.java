package lk.epola.price.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Market price of one produce on one day, worked out from the listings
 * (decision D3). Only past days are stored; today is worked out live.
 */
@Entity
@Table(name = "daily_prices", uniqueConstraints = @UniqueConstraint(
        name = "uk_price_produce_day", columnNames = {"produce_id", "market_date"}))
public class DailyPrice extends BaseEntity {

    @Column(name = "produce_id", nullable = false, updatable = false)
    private Long produceId;

    @Column(name = "produce_name", nullable = false, length = 40)
    private String produceName;

    @Column(name = "market_date", nullable = false, updatable = false)
    private LocalDate marketDate;

    @Column(name = "avg_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal avgPrice;

    @Column(name = "min_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal minPrice;

    @Column(name = "max_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal maxPrice;

    @Column(name = "seller_count", nullable = false)
    private int sellerCount;

    @Column(name = "total_kg", nullable = false)
    private int totalKg;

    protected DailyPrice() {
        // for JPA
    }

    public DailyPrice(Long produceId, String produceName, LocalDate marketDate) {
        this.produceId = produceId;
        this.produceName = produceName;
        this.marketDate = marketDate;
    }

    /** Sets the day's figures. */
    public void update(BigDecimal avgPrice, BigDecimal minPrice, BigDecimal maxPrice, int sellerCount, int totalKg) {
        this.avgPrice = avgPrice;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.sellerCount = sellerCount;
        this.totalKg = totalKg;
    }

    public Long getProduceId() {
        return produceId;
    }

    public String getProduceName() {
        return produceName;
    }

    public LocalDate getMarketDate() {
        return marketDate;
    }

    public BigDecimal getAvgPrice() {
        return avgPrice;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public int getSellerCount() {
        return sellerCount;
    }

    public int getTotalKg() {
        return totalKg;
    }
}
