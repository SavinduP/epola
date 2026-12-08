package lk.epola.listing.repository;

import lk.epola.listing.model.Listing;
import lk.epola.listing.model.ListingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface ListingRepository extends JpaRepository<Listing, Long> {

    List<Listing> findByMarketDate(LocalDate marketDate);

    List<Listing> findBySellerIdAndMarketDate(Long sellerId, LocalDate marketDate);

    List<Listing> findByMarketDateAndStatusAndProduceIdIn(LocalDate marketDate, ListingStatus status,
                                                         Collection<Long> produceIds);

    boolean existsBySellerIdAndProduceIdAndMarketDate(Long sellerId, Long produceId, LocalDate marketDate);

    long countByMarketDate(LocalDate marketDate);
}
