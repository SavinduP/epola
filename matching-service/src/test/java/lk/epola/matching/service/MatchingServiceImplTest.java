package lk.epola.matching.service;

import lk.epola.matching.client.ListingClient;
import lk.epola.matching.dto.MatchOption;
import lk.epola.matching.dto.MatchRequestBody;
import lk.epola.matching.dto.MatchResponse;
import lk.epola.matching.exception.ApiException;
import lk.epola.matching.model.MatchRequest;
import lk.epola.matching.model.MatchType;
import lk.epola.matching.model.StallAppearance;
import lk.epola.matching.repository.MatchRequestRepository;
import lk.epola.matching.repository.StallAppearanceRepository;
import lk.epola.matching.strategy.FewestStallsStrategy;
import lk.epola.matching.strategy.LowestTotalStrategy;
import lk.epola.matching.strategy.OneStopStrategy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MatchingServiceImplTest {

    @Mock
    private ListingClient listingClient;
    @Mock
    private MatchRequestRepository requests;
    @Mock
    private StallAppearanceRepository appearances;

    private ExecutorService pool;
    private MatchingServiceImpl service;

    @BeforeEach
    void setUp() {
        pool = Executors.newFixedThreadPool(3);
        // Spring would inject the strategies in @Order order; the service sorts the options anyway.
        service = new MatchingServiceImpl(listingClient,
                List.of(new OneStopStrategy(), new LowestTotalStrategy(), new FewestStallsStrategy()),
                pool, requests, appearances);
    }

    @AfterEach
    void tearDown() {
        pool.shutdownNow();
    }

    private static ListingClient.Offer offer(long id, long seller, String stall, long produce, String name, int price,
                                             int free, int min) {
        return new ListingClient.Offer(id, seller, "Seller " + seller, stall, "Stall " + stall, produce, name,
                BigDecimal.valueOf(price), free, min, null);
    }

    private static MatchRequestBody body(Long... produceAndKg) {
        List<MatchRequestBody.Item> items = new java.util.ArrayList<>();
        for (int i = 0; i < produceAndKg.length; i += 2) {
            items.add(new MatchRequestBody.Item(produceAndKg[i], produceAndKg[i + 1].intValue()));
        }
        return new MatchRequestBody(items, null);
    }

    @Test
    @DisplayName("an item nobody has is reported as unavailable and left out of all options")
    void itemNobodyHas() {
        when(listingClient.available(anyCollection())).thenReturn(List.of(
                offer(1, 3, "B-12", 1, "Tomato", 190, 400, 10),
                offer(2, 6, "D-02", 15, "Lime", 420, 30, 2)));
        when(requests.save(any(MatchRequest.class))).thenAnswer(i -> i.getArgument(0));

        MatchResponse r = service.match(1L, body(1L, 100L, 15L, 500L, 9L, 10L));

        assertThat(r.options()).extracting(MatchOption::type)
                .containsExactly(MatchType.LOWEST_TOTAL, MatchType.FEWEST_STALLS, MatchType.ONE_STOP);
        assertThat(r.options()).allMatch(MatchOption::possible);
        assertThat(r.options().get(0).lines()).hasSize(1);
        assertThat(r.unavailable()).extracting(MatchResponse.UnavailableItem::produceId).containsExactly(15L, 9L);
        assertThat(r.unavailable().get(0).reason()).contains("most is 30 kg");
        assertThat(r.unavailable().get(1).reason()).isEqualTo("No seller has this today");
    }

    @Test
    @DisplayName("the basket and one appearance per seller per option are saved")
    void savesRequestAndAppearances() {
        when(listingClient.available(anyCollection())).thenReturn(List.of(
                offer(1, 3, "B-12", 1, "Tomato", 190, 400, 10)));
        when(requests.save(any(MatchRequest.class))).thenAnswer(i -> i.getArgument(0));

        service.match(1L, body(1L, 50L));

        ArgumentCaptor<List<StallAppearance>> saved = ArgumentCaptor.captor();
        verify(appearances).saveAll(saved.capture());
        assertThat(saved.getValue()).hasSize(3).allMatch(a -> a.getSellerId() == 3L);
    }

    @Test
    @DisplayName("the same produce twice → 400 before calling listing-service")
    void duplicateProduce() {
        assertThatThrownBy(() -> service.match(1L, body(1L, 10L, 1L, 20L)))
                .isInstanceOf(ApiException.class);
        verifyNoInteractions(listingClient);
    }

    @Test
    @DisplayName("listing-service down → 503 is passed on and nothing is saved")
    void listingServiceDown() {
        when(listingClient.available(anyCollection()))
                .thenThrow(ApiException.unavailable("The listing service is not available right now"));

        assertThatThrownBy(() -> service.match(1L, body(1L, 10L)))
                .isInstanceOf(ApiException.class);
        verify(requests, never()).save(any());
    }
}
