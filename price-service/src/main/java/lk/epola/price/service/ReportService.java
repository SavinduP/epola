package lk.epola.price.service;

import lk.epola.price.dto.SellerReport;

/** The seller's daily report (seller dashboard). */
public interface ReportService {

    /**
     * Calls listing- and matching-service in parallel and compares the
     * seller's prices with today's averages. If one service is down, the rest
     * is still returned with a warning (never a 500).
     */
    SellerReport sellerToday(Long sellerId);
}
