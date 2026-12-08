package lk.epola.seller.service;

import lk.epola.seller.dto.CreateSellerRequest;
import lk.epola.seller.dto.SellerResponse;
import lk.epola.seller.dto.SellerSummary;
import lk.epola.seller.dto.UpdateSellerRequest;
import lk.epola.seller.exception.ApiException;
import lk.epola.seller.model.Farmer;
import lk.epola.seller.model.Seller;
import lk.epola.seller.model.Stallholder;
import lk.epola.seller.repository.SellerRepository;
import lk.epola.seller.repository.StallholderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Transactional
public class SellerServiceImpl implements SellerService {

    private final SellerRepository sellers;
    private final StallholderRepository stallholders;

    public SellerServiceImpl(SellerRepository sellers, StallholderRepository stallholders) {
        this.sellers = sellers;
        this.stallholders = stallholders;
    }

    @Override
    @Transactional(readOnly = true)
    public SellerResponse mine(Long userId) {
        return SellerResponse.from(find(userId));
    }

    @Override
    public SellerResponse updateMine(Long userId, UpdateSellerRequest r) {
        Seller seller = find(userId);
        seller.updateCommon(r.displayName().trim(), r.phone(), trimToNull(r.about()));

        // Polymorphic data: each type has its own fields and rules.
        if (seller instanceof Stallholder st) {
            String code = requireStall(r.stallCode(), r.zone());
            if (!code.equals(st.getStallCode()) && stallholders.existsByStallCode(code)) {
                throw ApiException.field("stallCode", "Stall " + code + " already belongs to another seller");
            }
            st.moveStall(code, r.zone());
        } else if (seller instanceof Farmer f) {
            f.updateFarm(requireFarm(r.farmLocation()), trimToNull(r.farmSize()));
        }
        return SellerResponse.from(seller);
    }

    @Override
    @Transactional(readOnly = true)
    public SellerResponse byId(Long sellerId) {
        return SellerResponse.from(find(sellerId));
    }

    @Override
    public SellerSummary create(CreateSellerRequest r) {
        if (sellers.existsByUserId(r.userId())) {
            throw ApiException.ruleBroken("This account already has a seller profile");
        }
        Seller seller;
        if ("STALLHOLDER".equals(r.type())) {
            String code = requireStall(r.stallCode(), r.zone());
            if (stallholders.existsByStallCode(code)) {
                throw ApiException.field("stallCode", "Stall " + code + " already belongs to another seller");
            }
            seller = new Stallholder(r.userId(), r.displayName().trim(), r.phone(), null, code, r.zone());
        } else {
            seller = new Farmer(r.userId(), r.displayName().trim(), r.phone(), null,
                    requireFarm(r.farmLocation()), trimToNull(r.farmSize()));
        }
        return SellerSummary.from(sellers.save(seller));
    }

    @Override
    @Transactional(readOnly = true)
    public SellerSummary summary(Long sellerId) {
        return SellerSummary.from(find(sellerId));
    }

    private Seller find(Long userId) {
        return sellers.findByUserId(userId)
                .orElseThrow(() -> ApiException.notFound("No seller profile found for this account"));
    }

    /** Stallholders must give both stall number and zone. Returns the stall code in capitals. */
    private static String requireStall(String stallCode, String zone) {
        Map<String, String> missing = new LinkedHashMap<>();
        if (stallCode == null || stallCode.isBlank()) {
            missing.put("stallCode", "Please enter your stall number, e.g. B-12");
        }
        if (zone == null || zone.isBlank()) {
            missing.put("zone", "Please choose your zone");
        }
        if (!missing.isEmpty()) {
            throw ApiException.fields(missing);
        }
        return stallCode.trim().toUpperCase();
    }

    private static String requireFarm(String farmLocation) {
        if (farmLocation == null || farmLocation.isBlank()) {
            throw ApiException.field("farmLocation", "Please enter where your farm is");
        }
        return farmLocation.trim();
    }

    private static String trimToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}