package lk.epola.matching.service;

import lk.epola.matching.dto.AppearanceCount;
import lk.epola.matching.dto.LastBasketResponse;
import lk.epola.matching.dto.MatchRequestBody;
import lk.epola.matching.dto.MatchResponse;

import java.time.LocalDate;


public interface MatchingService {

    /**
     * Gets live stock from listing-service, runs the three strategies in parallel,
     * saves the basket and the stalls shown, and returns the options.
     *
     * @throws lk.epola.matching.exception.ApiException if listing-service is down (503)
     */
    MatchResponse match(Long buyerId, MatchRequestBody body);

    
    LastBasketResponse last(Long buyerId);

    
    AppearanceCount appearances(Long sellerId, LocalDate date);
}
