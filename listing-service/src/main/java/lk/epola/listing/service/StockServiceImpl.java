package lk.epola.listing.service;

import lk.epola.listing.dto.ListingResponse;
import lk.epola.listing.model.Listing;
import lk.epola.listing.model.ListingStatus;
import lk.epola.listing.repository.ListingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Service
@Transactional
public class StockServiceImpl implements StockService {

    private final ListingRepository listings;

    public StockServiceImpl(ListingRepository listings) {
        this.listings = listings;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingResponse> availableFor(Collection<Long> produceIds) {
        return listings.findByMarketDateAndStatusAndProduceIdIn(LocalDate.now(), ListingStatus.AVAILABLE, produceIds)
                .stream()
                .filter(l -> l.getQtyKg() > 0)
                .map(ListingResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingResponse> today() {
        return listings.findByMarketDate(LocalDate.now()).stream().map(ListingResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingResponse> todayForSeller(Long sellerId) {
        return listings.findBySellerIdAndMarketDate(sellerId, LocalDate.now()).stream()
                .map(ListingResponse::from).toList();
    }
}
