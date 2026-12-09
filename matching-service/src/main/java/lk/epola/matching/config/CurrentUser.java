package lk.epola.matching.config;

import lk.epola.matching.exception.ApiException;


public record CurrentUser(Long id, String role, String name) {

    public static final String BUYER = "BUYER";
    public static final String SELLER = "SELLER";

    public boolean isBuyer() {
        return BUYER.equals(role);
    }

    public boolean isSeller() {
        return SELLER.equals(role);
    }

    /** @throws ApiException unless the user is a buyer */
    public CurrentUser requireBuyer() {
        if (!isBuyer()) {
            throw ApiException.forbidden("Only buyers can do this");
        }
        return this;
    }

    /** @throws ApiException unless the user is a seller */
    public CurrentUser requireSeller() {
        if (!isSeller()) {
            throw ApiException.forbidden("Only sellers can do this");
        }
        return this;
    }
}
