package lk.epola.seller.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("STALLHOLDER")
public class Stallholder extends Seller {

    @Column(length = 10)
    private String stallCode;

    @Column(length = 2)
    private String zone;

    protected Stallholder() {
        // required by JPA
    }

    public Stallholder(Long userId, String displayName, String phone, String stallCode, String zone) {
        super(userId, displayName, phone);
        this.stallCode = stallCode;
        this.zone = zone;
    }

    public String getStallCode() {
        return stallCode;
    }

    public String getZone() {
        return zone;
    }

    @Override
    public SellerType type() {
        return SellerType.STALLHOLDER;
    }

    @Override
    public String locationLabel() {
        return "Stall " + stallCode + ", zone " + zone;
    }
}