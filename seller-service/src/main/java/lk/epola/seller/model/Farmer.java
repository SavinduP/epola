package lk.epola.seller.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("FARMER")
public class Farmer extends Seller {

    @Column(length = 80)
    private String farmLocation;

    @Column(length = 40)
    private String farmSize;

    protected Farmer() {
        // required by JPA
    }

    public Farmer(Long userId, String displayName, String phone, String farmLocation, String farmSize) {
        super(userId, displayName, phone);
        this.farmLocation = farmLocation;
        this.farmSize = farmSize;
    }

    public String getFarmLocation() {
        return farmLocation;
    }

    public String getFarmSize() {
        return farmSize;
    }

    @Override
    public SellerType type() {
        return SellerType.FARMER;
    }

    @Override
    public String locationLabel() {
        return farmLocation;
    }
}