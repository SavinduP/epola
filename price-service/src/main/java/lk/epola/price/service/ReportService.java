package lk.epola.price.service;

import lk.epola.price.dto.SellerReport;

/** Builds the daily performance and pricing report for a seller. */
public interface ReportService {

    /**
     * Combines the seller's listings from listing-service, match appearances from
     * matching-service, and today's market averages; degrades gracefully with warnings
     * when a downstream service is unavailable.
     */
    SellerReport sellerToday(Long sellerId);
}
