package lk.epola.listing.dto;

import lk.epola.listing.model.Listing;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ListingResponse(Long id, Long sellerId, String sellerName, String stallCode, String locationLabel,
                              Long produceId, String produceName, String category, String icon, String gradeNote,
                              BigDecimal pricePerKg, int qtyKg, int minOrderKg,
                              String status, LocalDate marketDate,
                              LocalDateTime updatedAt) {

    public static ListingResponse from(Listing l) {
        return new ListingResponse(l.getId(), l.getSellerId(), l.getSellerName(), l.getStallCode(),
                l.getLocationLabel(), l.getProduce().getId(), l.getProduce().getName(),
                l.getProduce().getCategory().name(), l.getProduce().getIcon(), l.getGradeNote(), l.getPricePerKg(),
                l.getQtyKg(), l.getMinOrderKg(), l.getStatus().name(),
                l.getMarketDate(), l.getUpdatedAt());
    }
}
