package lk.epola.seller.service;

import lk.epola.seller.dto.CreateSellerRequest;
import lk.epola.seller.dto.SellerResponse;
import lk.epola.seller.dto.SellerSummary;
import lk.epola.seller.dto.UpdateSellerRequest;
import lk.epola.seller.exception.ApiException;
import lk.epola.seller.model.Farmer;
import lk.epola.seller.model.Seller;
import lk.epola.seller.model.Stallholder;
import lk.epola.seller.repository.SellerRepository;
import lk.epola.seller.repository.StallholderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SellerServiceImplTest {

    @Mock
    private SellerRepository sellers;
    @Mock
    private StallholderRepository stallholders;
    @InjectMocks
    private SellerServiceImpl service;

    private static CreateSellerRequest stallholder(String stallCode, String zone) {
        return new CreateSellerRequest(20L, "STALLHOLDER", "New Stall", "0712000020", stallCode, zone,
                null, null);
    }

    @Test
    @DisplayName("stallholder without stall code or zone → 400 with both fields")
    void stallholderWithoutStallCode() {
        when(sellers.existsByUserId(20L)).thenReturn(false);

        assertThatThrownBy(() -> service.create(stallholder(null, " ")))
                .isInstanceOf(ApiException.class)
                .satisfies(e -> assertThat(((ApiException) e).getFields())
                        .containsKeys("stallCode", "zone"));
        verify(sellers, never()).save(any());
    }

    @Test
    @DisplayName("duplicate stall code → 400 on stallCode")
    void duplicateStallCode() {
        when(sellers.existsByUserId(20L)).thenReturn(false);
        when(stallholders.existsByStallCode("B-12")).thenReturn(true);

        assertThatThrownBy(() -> service.create(stallholder("b-12", "B")))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("highlighted");
        verify(sellers, never()).save(any());
    }

    @Test
    @DisplayName("new stallholder gets a summary for listing-service")
    void createStallholder() {
        when(sellers.existsByUserId(20L)).thenReturn(false);
        when(stallholders.existsByStallCode("E-07")).thenReturn(false);
        when(sellers.save(any(Seller.class))).thenAnswer(i -> i.getArgument(0));

        SellerSummary summary = service.create(stallholder("e-07", "a"));

        assertThat(summary.stallCode()).isEqualTo("E-07");
        assertThat(summary.locationLabel()).isEqualTo("Stall E-07 · Zone A");
        assertThat(summary.type()).isEqualTo("STALLHOLDER");
    }

    @Test
    @DisplayName("farmer without farm location → 400 on farmLocation")
    void farmerNeedsLocation() {
        when(sellers.existsByUserId(21L)).thenReturn(false);
        CreateSellerRequest farmer = new CreateSellerRequest(21L, "FARMER", "Farm", "0712000021", null, null,
                "  ", null);

        assertThatThrownBy(() -> service.create(farmer))
                .isInstanceOf(ApiException.class)
                .satisfies(e -> assertThat(((ApiException) e).getFields()).containsKey("farmLocation"));
    }

    @Test
    @DisplayName("a second profile for the same account is refused")
    void onlyOneProfilePerAccount() {
        when(sellers.existsByUserId(20L)).thenReturn(true);
        assertThatThrownBy(() -> service.create(stallholder("E-07", "A"))).isInstanceOf(ApiException.class);
    }

    @Test
    @DisplayName("moving to a stall that belongs to someone else is refused")
    void cannotTakeAnotherSellersStall() {
        Stallholder sunil = new Stallholder(3L, "Sunil", "0712000003", null, "B-12", "B");
        when(sellers.findByUserId(3L)).thenReturn(Optional.of(sunil));
        when(stallholders.existsByStallCode("A-05")).thenReturn(true);
        UpdateSellerRequest move = new UpdateSellerRequest("Sunil", "0712000003", null, "A-05", "A", null, null);

        assertThatThrownBy(() -> service.updateMine(3L, move)).isInstanceOf(ApiException.class);
        assertThat(sunil.getStallCode()).isEqualTo("B-12");
    }

    @Test
    @DisplayName("unknown seller → 404")
    void unknownSeller() {
        when(sellers.findByUserId(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.byId(99L)).isInstanceOf(ApiException.class);
    }
}