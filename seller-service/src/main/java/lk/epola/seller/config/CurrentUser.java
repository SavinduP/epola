package lk.epola.seller.config;

import lk.epola.seller.exception.ApiException;

/**
 * The signed-in user, taken from the headers the API gateway adds after it
 * has checked the JWT (X-User-Id, X-User-Role, X-User-Name).
 * Controllers get it as a method parameter (see CurrentUserResolver).
 */
public record CurrentUser(Long id, String role, String name) {

    public static final String BUYER = "BUYER";
    public static final String SELLER = "SELLER";

    public boolean isBuyer() {
        return BUYER.equals(role);
    }

    public boolean isSeller() {
        return SELLER.equals(role);
    }

    /** Throws 403 unless the user is a buyer. */
    public CurrentUser requireBuyer() {
        if (!isBuyer()) {
            throw ApiException.forbidden("Only buyers can do this");
        }
        return this;
    }

    /** Throws 403 unless the user is a seller. */
    public CurrentUser requireSeller() {
        if (!isSeller()) {
            throw ApiException.forbidden("Only sellers can do this");
        }
        return this;
    }
}