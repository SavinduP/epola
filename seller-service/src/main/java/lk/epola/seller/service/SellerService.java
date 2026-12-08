package lk.epola.seller.service;

import lk.epola.seller.dto.CreateSellerRequest;
import lk.epola.seller.dto.SellerResponse;
import lk.epola.seller.dto.SellerSummary;
import lk.epola.seller.dto.UpdateSellerRequest;

/** Farmer and stallholder profiles. "Seller id" is always the seller's user id. */
public interface SellerService {

    /** The signed-in seller's own profile. */
    SellerResponse mine(Long userId);

    /** Edits the signed-in seller's profile (not the seller type). */
    SellerResponse updateMine(Long userId, UpdateSellerRequest request);

    /** A seller's public profile, as buyers see it. */
    SellerResponse byId(Long sellerId);

    /** Creates the profile when a seller signs up (called by user-service). */
    SellerSummary create(CreateSellerRequest request);

    /** Name, type, stall code and location label (called by listing-service). */
    SellerSummary summary(Long sellerId);
}