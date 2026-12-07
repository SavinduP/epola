package lk.epola.listing.service;

import lk.epola.listing.client.SellerClient;
import lk.epola.listing.dto.CreateListingRequest;
import lk.epola.listing.dto.ListingResponse;
import lk.epola.listing.dto.UpdateListingRequest;
import lk.epola.listing.exception.ApiException;
import lk.epola.listing.model.Listing;
import lk.epola.listing.model.ListingStatus;
import lk.epola.listing.model.Produce;
import lk.epola.listing.repository.ListingRepository;
import lk.epola.listing.repository.ProduceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

@Service
@Transactional
public class ListingServiceImpl implements ListingService {

    private final ListingRepository listings;
    private final ProduceRepository produce;
    private final SellerClient sellerClient;

    public ListingServiceImpl(ListingRepository listings, ProduceRepository produce, SellerClient sellerClient) {
        this.listings = listings;
        this.produce = produce;
        this.sellerClient = sellerClient;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingResponse> search(Search s) {
        Predicate<Listing> matches = l -> true;
        if (s.q() != null && !s.q().isBlank()) {
            String q = s.q().trim().toLowerCase(Locale.ROOT);
            matches = matches.and(l -> l.getProduce().getName().toLowerCase(Locale.ROOT).contains(q)
                    || l.getSellerName().toLowerCase(Locale.ROOT).contains(q)
                    || (l.getStallCode() != null && l.getStallCode().toLowerCase(Locale.ROOT).contains(q)));
        }
        if (s.category() != null && !s.category().isBlank()) {
            matches = matches.and(l -> l.getProduce().getCategory().name().equalsIgnoreCase(s.category()));
        }
        if (s.produceId() != null) {
            matches = matches.and(l -> l.getProduce().getId().equals(s.produceId()));
        }
        if (s.minQty() != null) {
            matches = matches.and(l -> l.getQtyKg() >= s.minQty());
        }
        if (s.maxPrice() != null) {
            matches = matches.and(l -> l.getPricePerKg().compareTo(s.maxPrice()) <= 0);
        }
        if (s.availableOnly()) {
            matches = matches.and(l -> l.getStatus() == ListingStatus.AVAILABLE && l.getQtyKg() > 0);
        }
        return listings.findByMarketDate(LocalDate.now()).stream()
                .filter(matches)
                .sorted(order(s.sort()))
                .map(ListingResponse::from)
                .toList();
    }

    private static Comparator<Listing> order(String sort) {
        Comparator<Listing> available = Comparator.comparing(l -> l.getStatus() != ListingStatus.AVAILABLE);
        Comparator<Listing> chosen = switch (sort == null ? "price" : sort.toLowerCase(Locale.ROOT)) {
            case "stock" -> Comparator.comparingInt(Listing::getQtyKg).reversed();
            case "updated" -> Comparator.comparing(Listing::getUpdatedAt).reversed();
            default -> Comparator.comparing(Listing::getPricePerKg);
        };
        return available.thenComparing(chosen).thenComparing(Listing::getId);
    }

    @Override
    @Transactional(readOnly = true)
    public ListingResponse byId(Long id) {
        return ListingResponse.from(find(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingResponse> mine(Long sellerId) {
        return listings.findBySellerIdAndMarketDate(sellerId, LocalDate.now()).stream()
                .sorted(Comparator.comparing((Listing l) -> l.getProduce().getName()))
                .map(ListingResponse::from)
                .toList();
    }

    @Override
    public ListingResponse create(Long sellerId, CreateListingRequest r) {
        Produce item = produce.findById(r.produceId())
                .orElseThrow(() -> ApiException.field("produceId", "Please choose a produce from the list"));
        LocalDate today = LocalDate.now();
        if (listings.existsBySellerIdAndProduceIdAndMarketDate(sellerId, item.getId(), today)) {
            throw ApiException.ruleBroken("You already have a " + item.getName()
                    + " listing today. Edit it instead of adding a new one");
        }
        if (r.minOrderKg() > r.qtyKg()) {
            throw ApiException.field("minOrderKg", "Minimum order cannot be more than the quantity");
        }
        // Call ②: copy the seller's name and stall so search never needs to call seller-service.
        SellerClient.SellerSummary seller = sellerClient.summary(sellerId);
        Listing listing = new Listing(sellerId, seller.displayName(), seller.stallCode(), seller.locationLabel(),
                item, trim(r.gradeNote()), r.pricePerKg(), r.qtyKg(), r.minOrderKg(), today);
        return ListingResponse.from(listings.save(listing));
    }

    @Override
    public ListingResponse update(Long sellerId, Long listingId, UpdateListingRequest r) {
        Listing listing = owned(sellerId, listingId);
        if (r.minOrderKg() > r.qtyKg()) {
            throw ApiException.field("minOrderKg", "Minimum order cannot be more than the quantity");
        }
        listing.updateDetails(trim(r.gradeNote()), r.pricePerKg(), r.qtyKg(), r.minOrderKg());
        return ListingResponse.from(listing);
    }

    @Override
    public void delete(Long sellerId, Long listingId) {
        Listing listing = owned(sellerId, listingId);
        listings.delete(listing);
    }

    @Override
    public ListingResponse markSoldOut(Long sellerId, Long listingId) {
        Listing listing = owned(sellerId, listingId);
        listing.markSoldOut();
        return ListingResponse.from(listing);
    }

    @Override
    public ListingResponse markAvailable(Long sellerId, Long listingId) {
        Listing listing = owned(sellerId, listingId);
        listing.markAvailable();
        return ListingResponse.from(listing);
    }

    private Listing find(Long id) {
        return listings.findById(id).orElseThrow(() -> ApiException.notFound("Listing " + id + " was not found"));
    }

    private Listing owned(Long sellerId, Long listingId) {
        Listing listing = find(listingId);
        if (!listing.getSellerId().equals(sellerId)) {
            throw ApiException.forbidden("You can only change your own listings");
        }
        return listing;
    }

    private static String trim(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
