package lk.epola.listing.model;

import lk.epola.listing.exception.ApiException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ListingTest {

    private static Listing tomato(int qty) {
        Produce produce = new Produce("Tomato", ProduceCategory.VEGETABLES, "tomato");
        return new Listing(3L, "Sunil Perera", "B-12", "Stall B-12 · Zone B", produce, "Grade A",
                BigDecimal.valueOf(190), qty, 10, LocalDate.now());
    }

    @Test
    @DisplayName("a new listing is AVAILABLE with the given stock")
    void newListing() {
        Listing l = tomato(100);
        assertThat(l.getStatus()).isEqualTo(ListingStatus.AVAILABLE);
        assertThat(l.getQtyKg()).isEqualTo(100);
        assertThat(l.getMinOrderKg()).isEqualTo(10);
    }

    @Test
    @DisplayName("minimum order cannot be more than the quantity → 422")
    void minOrderAboveQuantity() {
        assertThatThrownBy(() -> tomato(5)).isInstanceOf(ApiException.class)
                .hasMessage("Minimum order cannot be more than the quantity");
        Listing l = tomato(100);
        assertThatThrownBy(() -> l.updateDetails(null, BigDecimal.TEN, 100, 200)).isInstanceOf(ApiException.class);
        assertThat(l.getQtyKg()).isEqualTo(100);
    }

    @Test
    @DisplayName("updateDetails changes price, stock and note")
    void updateDetails() {
        Listing l = tomato(100);
        l.updateDetails("New", BigDecimal.valueOf(185), 80, 5);
        assertThat(l.getPricePerKg()).isEqualByComparingTo("185");
        assertThat(l.getQtyKg()).isEqualTo(80);
        assertThat(l.getGradeNote()).isEqualTo("New");
    }

    @Test
    @DisplayName("sold out and back to available")
    void soldOutAndBack() {
        Listing l = tomato(100);
        l.markSoldOut();
        assertThat(l.getStatus()).isEqualTo(ListingStatus.SOLD_OUT);
        l.markAvailable();
        assertThat(l.getStatus()).isEqualTo(ListingStatus.AVAILABLE);
    }

}
