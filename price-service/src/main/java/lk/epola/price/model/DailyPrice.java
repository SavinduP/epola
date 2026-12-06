package lk.epola.price.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
        name = "daily_prices",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_daily_price_produce_date",
                columnNames = {"produce_id", "market_date"}
        )
)
public class DailyPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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
        // required by JPA
    }

    public DailyPrice(Long produceId, String produceName, LocalDate marketDate) {
        this.produceId = produceId;
        this.produceName = produceName;
        this.marketDate = marketDate;
    }

    public void update(BigDecimal avgPrice, BigDecimal minPrice, BigDecimal maxPrice,
                       int sellerCount, int totalKg) {
        this.avgPrice = avgPrice;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.sellerCount = sellerCount;
        this.totalKg = totalKg;
    }

    public Long getId() {
        return id;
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
