package lk.epola.listing.service;

import lk.epola.listing.dto.ListingResponse;

import java.util.Collection;
import java.util.List;

public interface StockService {

    List<ListingResponse> availableFor(Collection<Long> produceIds);

    List<ListingResponse> today();

    List<ListingResponse> todayForSeller(Long sellerId);
}
