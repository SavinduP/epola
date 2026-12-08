package lk.epola.seller.dto;

import lk.epola.seller.model.Seller;
import lk.epola.seller.model.Stallholder;

/** What listing-service copies onto a new listing. */
public record SellerSummary(Long id, String displayName, String type, String stallCode, String locationLabel,
                            String phone) {

    public static SellerSummary from(Seller s) {
        String stallCode = s instanceof Stallholder st ? st.getStallCode() : null;
        return new SellerSummary(s.getUserId(), s.getDisplayName(), s.type().name(), stallCode, s.locationLabel(),
                s.getPhone());
    }
}