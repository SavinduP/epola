package lk.epola.listing.service;

import lk.epola.listing.client.SellerClient;
import lk.epola.listing.dto.CreateListingRequest;
import lk.epola.listing.dto.ListingResponse;
import lk.epola.listing.exception.ApiException;
import lk.epola.listing.model.Listing;
import lk.epola.listing.model.Produce;
import lk.epola.listing.model.ProduceCategory;
import lk.epola.listing.repository.ListingRepository;
import lk.epola.listing.repository.ProduceRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListingServiceImplTest {

    @Mock
    private ListingRepository listings;
    @Mock
    private ProduceRepository produce;
    @Mock
    private SellerClient sellerClient;
    @InjectMocks
    private ListingServiceImpl service;

    private static Produce produce(long id, String name) {
        Produce p = new Produce(name, ProduceCategory.VEGETABLES, name.toLowerCase());
        ReflectionTestUtils.setField(p, "id", id);
        return p;
    }

    private static Listing listing(long id, long sellerId, Produce p, int price) {
        Listing l = new Listing(sellerId, "Seller " + sellerId, "B-1" + sellerId, "Stall", p, null,
                BigDecimal.valueOf(price), 100, 5, LocalDate.now());
        ReflectionTestUtils.setField(l, "id", id);
        return l;
    }

    @Test
    @DisplayName("duplicate listing for the same produce on the same day → 422, seller-service not called")
    void duplicateSameDay() {
        Produce tomato = produce(1, "Tomato");
        when(produce.findById(1L)).thenReturn(Optional.of(tomato));
        when(listings.existsBySellerIdAndProduceIdAndMarketDate(3L, 1L, LocalDate.now())).thenReturn(true);

        assertThatThrownBy(() -> service.create(3L, new CreateListingRequest(1L, null, BigDecimal.TEN, 10, 1)))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("already have a Tomato listing today");
        verify(sellerClient, never()).summary(any());
        verify(listings, never()).save(any());
    }

    @Test
    @DisplayName("new listing copies the seller's name and stall from seller-service (call ②)")
    void createCopiesSeller() {
        when(produce.findById(1L)).thenReturn(Optional.of(produce(1, "Tomato")));
        when(sellerClient.summary(7L)).thenReturn(new SellerClient.SellerSummary(7L, "Kamal Farm", "FARMER", null,
                "Farmer · Galewela", "0712000007"));
        when(listings.save(any(Listing.class))).thenAnswer(i -> i.getArgument(0));

        ListingResponse created = service.create(7L, new CreateListingRequest(1L, " firm ", BigDecimal.valueOf(180), 250, 20));

        assertThat(created.sellerName()).isEqualTo("Kamal Farm");
        assertThat(created.locationLabel()).isEqualTo("Farmer · Galewela");
        assertThat(created.stallCode()).isNull();
        assertThat(created.gradeNote()).isEqualTo("firm");
        assertThat(created.status()).isEqualTo("AVAILABLE");
    }

    @Test
    @DisplayName("search hides sold-out listings by default and sorts cheapest first")
    void searchHidesSoldOutAndSorts() {
        Produce tomato = produce(1, "Tomato");
        Listing cheap = listing(1, 7, tomato, 180);
        Listing dear = listing(2, 5, tomato, 200);
        Listing soldCheap = listing(3, 3, tomato, 150);
        soldCheap.markSoldOut();
        Listing sold = listing(4, 4, tomato, 160);
        sold.markSoldOut();
        when(listings.findByMarketDate(LocalDate.now())).thenReturn(List.of(dear, soldCheap, cheap, sold));

        List<ListingResponse> found = service.search(
                new ListingService.Search("tom", null, null, null, BigDecimal.valueOf(195), true, "price"));
        assertThat(found).extracting(ListingResponse::id).containsExactly(1L);

        List<ListingResponse> all = service.search(new ListingService.Search(null, null, null, null, null, false, null));
        assertThat(all).extracting(ListingResponse::id).containsExactly(1L, 2L, 3L, 4L);
    }

    @Test
    @DisplayName("min quantity filters on the listing's stock")
    void minQtyFilter() {
        Produce carrot = produce(2, "Carrot");
        Listing small = listing(5, 4, carrot, 235);
        small.updateDetails(null, BigDecimal.valueOf(235), 20, 5);
        when(listings.findByMarketDate(LocalDate.now())).thenReturn(List.of(small));

        assertThat(service.search(new ListingService.Search(null, null, 2L, 50, null, true, null))).isEmpty();
        assertThat(service.search(new ListingService.Search(null, null, 2L, 20, null, true, null))).hasSize(1);
    }

    @Test
    @DisplayName("a seller cannot change another seller's listing → 403")
    void notOwner() {
        when(listings.findById(eq(1L))).thenReturn(Optional.of(listing(1, 3, produce(1, "Tomato"), 190)));
        assertThatThrownBy(() -> service.markSoldOut(9L, 1L)).isInstanceOf(ApiException.class);
    }

    @Test
    @DisplayName("the owner can remove a listing; another seller cannot → 403")
    void deleteOwnListingOnly() {
        Listing l = listing(1, 3, produce(1, "Tomato"), 190);
        when(listings.findById(1L)).thenReturn(Optional.of(l));

        assertThatThrownBy(() -> service.delete(9L, 1L)).isInstanceOf(ApiException.class);
        verify(listings, never()).delete(any());

        service.delete(3L, 1L);
        verify(listings).delete(l);
    }
}
