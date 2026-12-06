package lk.epola.seller.model;

import jakarta.persistence.*;

@Entity
@Table(name = "sellers")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "seller_type")
public abstract class Seller {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(nullable = false)
    private String displayName;

    @Column(nullable = false)
    private String phone;

    @Column(length = 500)
    private String about;

    protected Seller() {
        // required by JPA
    }

    protected Seller(Long userId, String displayName, String phone) {
        this.userId = userId;
        this.displayName = displayName;
        this.phone = phone;
    }

    public Long getId() {
        return id;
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

    public abstract SellerType type();

    public abstract String locationLabel();
}