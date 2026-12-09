package lk.epola.listing.service;

import lk.epola.listing.dto.CreateListingRequest;
import lk.epola.listing.dto.ListingResponse;
import lk.epola.listing.dto.UpdateListingRequest;

import java.math.BigDecimal;
import java.util.List;

public interface ListingService {

    record Search(String q, String category, Long produceId, Integer minQty, BigDecimal maxPrice,
                  boolean availableOnly, String sort) {
    }

    List<ListingResponse> search(Search search);

    ListingResponse byId(Long id);

    List<ListingResponse> mine(Long sellerId);

    ListingResponse create(Long sellerId, CreateListingRequest request);

    ListingResponse update(Long sellerId, Long listingId, UpdateListingRequest request);

    void delete(Long sellerId, Long listingId);

    ListingResponse markSoldOut(Long sellerId, Long listingId);

    ListingResponse markAvailable(Long sellerId, Long listingId);
}
