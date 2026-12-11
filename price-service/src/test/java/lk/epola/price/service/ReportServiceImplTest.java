package lk.epola.price.service;

import lk.epola.price.client.ListingClient;
import lk.epola.price.client.MatchingClient;
import lk.epola.price.dto.SellerReport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock
    private ListingClient listingClient;
    @Mock
    private MatchingClient matchingClient;
    @Mock
    private PriceService priceService;

    private ReportServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ReportServiceImpl(listingClient, matchingClient, priceService, 5);
    }

    private static ListingClient.ListingView listing(long id, long produce, String name, int price, String status) {
        return new ListingClient.ListingView(id, 3L, "Sunil Perera", "B-12", produce, name, BigDecimal.valueOf(price),
                100, 10, status);
    }

    private void sunilListings() {
        when(listingClient.forSeller(3L)).thenReturn(List.of(
                listing(1, 1, "Tomato", 190, "AVAILABLE"),
                listing(2, 2, "Carrot", 255, "AVAILABLE"),
                listing(3, 5, "Cabbage", 130, "SOLD_OUT")));
        when(priceService.todayAverages()).thenReturn(Map.of(1L, new BigDecimal("190.00"),
                2L, new BigDecimal("242.00"), 5L, new BigDecimal("118.00")));
    }

    @Test
    @DisplayName("both services answer: counts, comparisons and a price tip when > 5% above average")
    void fullReport() {
        sunilListings();
        when(matchingClient.appearances(3L)).thenReturn(new MatchingClient.AppearanceCount(3L, LocalDate.now(), 4));

        SellerReport r = service.sellerToday(3L);

        assertThat(r.warnings()).isEmpty();
        assertThat(r.liveListings()).isEqualTo(2);
        assertThat(r.soldOut()).isEqualTo(1);
        assertThat(r.shownInMatchesToday()).isEqualTo(4);
        assertThat(r.listings()).extracting(SellerReport.Line::produceName).containsExactly("Cabbage", "Carrot", "Tomato");
        // Carrot 255 vs 242 is 5.4% above: tip. Tomato equal: no tip. Cabbage is sold out: no tip.
        assertThat(r.tips()).containsExactly(
                "Your carrot is Rs 13 above today's average. Buyers looking for the lowest total may skip you.");
    }

    @Test
    @DisplayName("matching-service down: the report still answers, the match count is null, with a warning")
    void matchingServiceDown() {
        sunilListings();
        when(matchingClient.appearances(3L)).thenThrow(new RuntimeException("Connection refused"));

        SellerReport r = service.sellerToday(3L);

        assertThat(r.warnings()).containsExactly("Match data is unavailable right now");
        assertThat(r.shownInMatchesToday()).isNull();
        assertThat(r.liveListings()).isEqualTo(2);
        assertThat(r.listings()).hasSize(3);
    }

    @Test
    @DisplayName("listing-service down: listings are null, prices are not even looked up, other parts still shown")
    void listingServiceDown() {
        when(listingClient.forSeller(3L)).thenThrow(new RuntimeException("down"));
        when(matchingClient.appearances(3L)).thenReturn(new MatchingClient.AppearanceCount(3L, LocalDate.now(), 0));

        SellerReport r = service.sellerToday(3L);

        assertThat(r.listings()).isNull();
        assertThat(r.liveListings()).isNull();
        assertThat(r.warnings()).containsExactly("Your listings are unavailable right now");
        assertThat(r.shownInMatchesToday()).isZero();
        verifyNoInteractions(priceService);
    }
}
