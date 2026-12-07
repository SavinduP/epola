package lk.epola.seller.dto;

import lk.epola.seller.model.Farmer;
import lk.epola.seller.model.Seller;
import lk.epola.seller.model.Stallholder;

/** A seller profile. Stallholder-only and farmer-only fields are null for the other type. */
public record SellerResponse(Long id, String type, String displayName, String phone, String about,
                             String stallCode, String zone, String farmLocation, String farmSize,
                             String locationLabel) {

    public static SellerResponse from(Seller s) {
        String stallCode = null;
        String zone = null;
        String farmLocation = null;
        String farmSize = null;
        if (s instanceof Stallholder st) {
            stallCode = st.getStallCode();
            zone = st.getZone();
        } else if (s instanceof Farmer f) {
            farmLocation = f.getFarmLocation();
            farmSize = f.getFarmSize();
        }
        return new SellerResponse(s.getUserId(), s.type().name(), s.getDisplayName(), s.getPhone(), s.getAbout(),
                stallCode, zone, farmLocation, farmSize, s.locationLabel());
    }
}