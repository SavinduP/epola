package lk.epola.seller.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * A seller at the market: either a Farmer or a Stallholder.
 * Both types share one table (SINGLE_TABLE with a seller_type column),
 * and each answers locationLabel() in its own way (polymorphism).
 * userId is the seller's user-service id ("seller id = user id").
 */
@Entity
@Table(name = "sellers")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "seller_type", discriminatorType = DiscriminatorType.STRING, length = 12)
public abstract class Seller extends BaseEntity {

    @Column(name = "user_id", nullable = false, unique = true, updatable = false)
    private Long userId;

    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;

    @Column(nullable = false, length = 10)
    private String phone;

    @Column(length = 500)
    private String about;

    protected Seller() {
        // for JPA
    }

    protected Seller(Long userId, String displayName, String phone, String about) {
        this.userId = userId;
        this.displayName = displayName;
        this.phone = phone;
        this.about = about;
    }

    /** "Stall B-12, zone B" or the farm location. */
    public abstract String locationLabel();

    public abstract SellerType type();

    /** Updates the fields every seller type has. */
    public void updateCommon(String displayName, String phone, String about) {
        this.displayName = displayName;
        this.phone = phone;
        this.about = about;
    }

    public Long getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getPhone() {
        return phone;
    }

    public String getAbout() {
        return about;
    }
}