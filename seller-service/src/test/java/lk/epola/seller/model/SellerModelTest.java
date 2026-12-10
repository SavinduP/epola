package lk.epola.seller.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Inheritance and polymorphism: one Seller type, two behaviours. */
class SellerModelTest {

    private final Seller stallholder = new Stallholder(3L, "Sunil Perera", "0712000003", null, "b-12", "b");
    private final Seller farmer = new Farmer(7L, "Kamal Farm", "0712000007", null, "Galewela", "3 acres");

    @Test
    @DisplayName("locationLabel() is different for each seller type")
    void locationLabelIsPolymorphic() {
        assertThat(stallholder.locationLabel()).isEqualTo("Stall B-12 · Zone B");
        assertThat(farmer.locationLabel()).isEqualTo("Farmer · Galewela");
        assertThat(stallholder.type()).isEqualTo(SellerType.STALLHOLDER);
        assertThat(farmer.type()).isEqualTo(SellerType.FARMER);
    }

    @Test
    @DisplayName("stall code and zone are stored in capitals")
    void stallCodeIsUpperCase() {
        Stallholder s = (Stallholder) stallholder;
        assertThat(s.getStallCode()).isEqualTo("B-12");
        assertThat(s.getZone()).isEqualTo("B");
    }
}