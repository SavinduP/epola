package lk.epola.listing.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lk.epola.listing.exception.ApiException;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "listings", uniqueConstraints = @UniqueConstraint(
        name = "uk_listing_seller_produce_day", columnNames = {"seller_id", "produce_id", "market_date"}))
public class Listing extends BaseEntity {

    @Column(name = "seller_id", nullable = false, updatable = false)
    private Long sellerId;

    @Column(name = "seller_name", nullable = false, length = 100)
    private String sellerName;

    @Column(name = "stall_code", length = 6)
    private String stallCode;

    @Column(name = "location_label", nullable = false, length = 80)
    private String locationLabel;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "produce_id", nullable = false, updatable = false)
    private Produce produce;

    @Column(name = "grade_note", length = 120)
    private String gradeNote;

    @Column(name = "price_per_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerKg;

    @Column(name = "qty_kg", nullable = false)
    private int qtyKg;

    @Column(name = "min_order_kg", nullable = false)
    private int minOrderKg;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ListingStatus status;

    @Column(name = "market_date", nullable = false, updatable = false)
    private LocalDate marketDate;

    @Version
    private Long version;

    protected Listing() {
    }

    public Listing(Long sellerId, String sellerName, String stallCode, String locationLabel, Produce produce,
                   String gradeNote, BigDecimal pricePerKg, int qtyKg, int minOrderKg, LocalDate marketDate) {
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.stallCode = stallCode;
        this.locationLabel = locationLabel;
        this.produce = produce;
        this.marketDate = marketDate;
        this.status = ListingStatus.AVAILABLE;
        updateDetails(gradeNote, pricePerKg, qtyKg, minOrderKg);
    }

    public void updateDetails(String gradeNote, BigDecimal pricePerKg, int qtyKg, int minOrderKg) {
        if (minOrderKg > qtyKg) {
            throw ApiException.ruleBroken("Minimum order cannot be more than the quantity");
        }
        this.gradeNote = gradeNote;
        this.pricePerKg = pricePerKg;
        this.qtyKg = qtyKg;
        this.minOrderKg = minOrderKg;
    }

    public void markSoldOut() {
        status = ListingStatus.SOLD_OUT;
    }

    public void markAvailable() {
        status = ListingStatus.AVAILABLE;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public String getSellerName() {
        return sellerName;
    }

    public String getStallCode() {
        return stallCode;
    }

    public String getLocationLabel() {
        return locationLabel;
    }

    public Produce getProduce() {
        return produce;
    }

    public String getGradeNote() {
        return gradeNote;
    }

    public BigDecimal getPricePerKg() {
        return pricePerKg;
    }

    public int getQtyKg() {
        return qtyKg;
    }

    public int getMinOrderKg() {
        return minOrderKg;
    }

    public ListingStatus getStatus() {
        return status;
    }

    public LocalDate getMarketDate() {
        return marketDate;
    }

    public Long getVersion() {
        return version;
    }
}
