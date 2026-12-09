package lk.epola.seller.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("STALLHOLDER")
public class Stallholder extends Seller {

    @Column(name = "stall_code", unique = true, length = 6)
    private String stallCode;

    @Column(length = 1)
    private String zone;

    protected Stallholder() {
        // for JPA
    }

    public Stallholder(Long userId, String displayName, String phone, String about, String stallCode,
                       String zone) {
        super(userId, displayName, phone, about);
        this.stallCode = stallCode.toUpperCase();
        this.zone = zone.toUpperCase();
    }

    @Override
    public String locationLabel() {
        return "Stall " + stallCode + " · Zone " + zone;
    }

    @Override
    public SellerType type() {
        return SellerType.STALLHOLDER;
    }

    public void moveStall(String stallCode, String zone) {
        this.stallCode = stallCode.toUpperCase();
        this.zone = zone.toUpperCase();
    }

    public String getStallCode() {
        return stallCode;
    }

    public String getZone() {
        return zone;
    }
}