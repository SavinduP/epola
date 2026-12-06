package lk.epola.price.config;

import lk.epola.price.exception.ApiException;

/**
 * The signed-in user, taken from the headers the API gateway adds after it
 * has checked the JWT ({@code X-User-Id}, {@code X-User-Role}, {@code X-User-Name}).
 * Controllers get it as a method parameter (see {@link CurrentUserResolver}).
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
