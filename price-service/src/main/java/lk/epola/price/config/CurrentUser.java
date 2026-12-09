package lk.epola.price.config;

import lk.epola.price.exception.ApiException;

/**
 * Authenticated user details extracted from gateway headers
 * ({@code X-User-Id}, {@code X-User-Role}, {@code X-User-Name}).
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

    /** Throws 403 unless the caller has the BUYER role. */
    public CurrentUser requireBuyer() {
        if (!isBuyer()) {
            throw ApiException.forbidden("Only buyers can do this");
        }
        return this;
    }

    /** Throws 403 unless the caller has the SELLER role. */
    public CurrentUser requireSeller() {
        if (!isSeller()) {
            throw ApiException.forbidden("Only sellers can do this");
        }
        return this;
    }
}
