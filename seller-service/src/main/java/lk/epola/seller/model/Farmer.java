package lk.epola.seller.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("FARMER")
public class Farmer extends Seller {

    @Column(name = "farm_location", length = 80)
    private String farmLocation;

    @Column(name = "farm_size", length = 40)
    private String farmSize;

    protected Farmer() {
        // for JPA
    }

    public Farmer(Long userId, String displayName, String phone, String about, String farmLocation,
                  String farmSize) {
        super(userId, displayName, phone, about);
        this.farmLocation = farmLocation;
        this.farmSize = farmSize;
    }

    @Override
    public String locationLabel() {
        return "Farmer · " + farmLocation;
    }

    @Override
    public SellerType type() {
        return SellerType.FARMER;
    }

    public void updateFarm(String farmLocation, String farmSize) {
        this.farmLocation = farmLocation;
        this.farmSize = farmSize;
    }

    public String getFarmLocation() {
        return farmLocation;
    }

    public String getFarmSize() {
        return farmSize;
    }
}