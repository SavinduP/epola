package lk.epola.price.service;

import lk.epola.price.client.ListingClient;
import lk.epola.price.dto.PriceToday;
import lk.epola.price.dto.TrendResponse;
import lk.epola.price.exception.ApiException;
import lk.epola.price.model.DailyPrice;
import lk.epola.price.repository.DailyPriceRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PriceServiceImplTest {

    @Mock
    private DailyPriceRepository prices;
    @Mock
    private ListingClient listingClient;
    @InjectMocks
    private PriceServiceImpl service;

    private static ListingClient.ListingView listing(long seller, long produce, String name, int price, int qty,
                                                     String status) {
        return new ListingClient.ListingView(seller * 100 + produce, seller, "S" + seller, null, produce, name,
                BigDecimal.valueOf(price), qty, 1, status);
    }

    private static DailyPrice row(long produce, String name, LocalDate day, int avg) {
        DailyPrice r = new DailyPrice(produce, name, day);
        r.update(BigDecimal.valueOf(avg), BigDecimal.valueOf(avg - 10), BigDecimal.valueOf(avg + 10), 3, 300);
        return r;
    }

    @Test
    @DisplayName("today: average, low, high, seller count and total kg per produce, from available listings only")
    void todayFigures() {
        when(listingClient.today()).thenReturn(List.of(
                listing(3, 1, "Tomato", 190, 400, "AVAILABLE"),
                listing(5, 1, "Tomato", 200, 300, "AVAILABLE"),
                listing(7, 1, "Tomato", 181, 250, "AVAILABLE"),
                listing(4, 1, "Tomato", 100, 50, "SOLD_OUT")));  // ignored

        List<PriceToday> list = service.today();

        assertThat(list).singleElement().satisfies(tomato -> {
            assertThat(tomato.avgPrice()).isEqualByComparingTo("190.33"); // (190 + 200 + 181) / 3, 2 decimals
            assertThat(tomato.minPrice()).isEqualByComparingTo("181");
            assertThat(tomato.maxPrice()).isEqualByComparingTo("200");
            assertThat(tomato.sellerCount()).isEqualTo(3);
            assertThat(tomato.totalKg()).isEqualTo(950);
            assertThat(tomato.weekChange()).isNull(); // no history 6 days ago
        });
    }

    @Test
    @DisplayName("7-day change: today − 6 days ago, with direction as text (up / down / same)")
    void weekChangeSign() {
        LocalDate today = LocalDate.now();
        when(listingClient.today()).thenReturn(List.of(
                listing(3, 1, "Tomato", 190, 100, "AVAILABLE"),
                listing(3, 2, "Carrot", 242, 100, "AVAILABLE"),
                listing(3, 3, "Beans", 315, 100, "AVAILABLE")));
        when(prices.findByMarketDate(today.minusDays(6))).thenReturn(List.of(
                row(1, "Tomato", today.minusDays(6), 203), row(2, "Carrot", today.minusDays(6), 220),
                row(3, "Beans", today.minusDays(6), 315)));

        List<PriceToday> list = service.today();

        assertThat(list).extracting(PriceToday::produceName).containsExactly("Beans", "Carrot", "Tomato");
        PriceToday tomato = list.get(2);
        assertThat(tomato.weekChange()).isEqualByComparingTo("-13");
        assertThat(tomato.direction()).isEqualTo("down");
        assertThat(tomato.weekChangePercent()).isEqualByComparingTo("-6.4");
        assertThat(list.get(1).direction()).isEqualTo("up");
        assertThat(list.get(0).direction()).isEqualTo("same");
    }

    @Test
    @DisplayName("trend: stored days first, then today's live point")
    void trendAddsToday() {
        LocalDate today = LocalDate.now();
        when(prices.findByProduceIdAndMarketDateBetweenOrderByMarketDateAsc(eq(1L), any(), any())).thenReturn(List.of(
                row(1, "Tomato", today.minusDays(2), 200), row(1, "Tomato", today.minusDays(1), 195)));
        when(listingClient.today()).thenReturn(List.of(listing(3, 1, "Tomato", 190, 100, "AVAILABLE")));

        TrendResponse trend = service.trend(1L, 7);

        assertThat(trend.points()).extracting(TrendResponse.Point::date)
                .containsExactly(today.minusDays(2), today.minusDays(1), today);
        assertThat(trend.points().get(2).avgPrice()).isEqualByComparingTo("190");
        assertThat(trend.produceName()).isEqualTo("Tomato");
    }

    @Test
    @DisplayName("trend days outside 1–30 → 400")
    void trendDaysRange() {
        assertThatThrownBy(() -> service.trend(1L, 0)).isInstanceOf(ApiException.class);
        assertThatThrownBy(() -> service.trend(1L, 31)).isInstanceOf(ApiException.class);
    }
}
