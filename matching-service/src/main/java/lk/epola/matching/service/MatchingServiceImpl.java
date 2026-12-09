package lk.epola.matching.service;

import lk.epola.matching.client.ListingClient;
import lk.epola.matching.dto.AppearanceCount;
import lk.epola.matching.dto.LastBasketResponse;
import lk.epola.matching.dto.MatchOption;
import lk.epola.matching.dto.MatchRequestBody;
import lk.epola.matching.dto.MatchResponse;
import lk.epola.matching.dto.OptionLine;
import lk.epola.matching.exception.ApiException;
import lk.epola.matching.model.MatchRequest;
import lk.epola.matching.model.StallAppearance;
import lk.epola.matching.repository.MatchRequestRepository;
import lk.epola.matching.repository.StallAppearanceRepository;
import lk.epola.matching.strategy.Basket;
import lk.epola.matching.strategy.MatchStrategy;
import lk.epola.matching.strategy.StockOffer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;

@Service
public class MatchingServiceImpl implements MatchingService {

    private static final Logger log = LoggerFactory.getLogger(MatchingServiceImpl.class);

    private final ListingClient listingClient;
    private final List<MatchStrategy> strategies;
    private final ExecutorService matchPool;
    private final MatchRequestRepository requests;
    private final StallAppearanceRepository appearances;

    public MatchingServiceImpl(ListingClient listingClient, List<MatchStrategy> strategies,
                               ExecutorService matchPool, MatchRequestRepository requests,
                               StallAppearanceRepository appearances) {
        this.listingClient = listingClient;
        this.strategies = strategies;
        this.matchPool = matchPool;
        this.requests = requests;
        this.appearances = appearances;
    }

    @Override
    public MatchResponse match(Long buyerId, MatchRequestBody body) {
        checkNoDuplicates(body);
        List<Long> produceIds = body.items().stream().map(MatchRequestBody.Item::produceId).toList();

        
        log.info("Asking listing-service for live offers for produce {}", produceIds);
        List<StockOffer> offers = listingClient.available(produceIds).stream().map(StockOffer::from).toList();

        
        List<Basket.Line> servable = new ArrayList<>();
        List<MatchResponse.UnavailableItem> unavailable = new ArrayList<>();
        for (MatchRequestBody.Item item : body.items()) {
            Basket.Line line = new Basket.Line(item.produceId(), item.kg());
            if (offers.stream().anyMatch(o -> o.canServe(line))) {
                servable.add(line);
            } else {
                unavailable.add(unavailable(line, offers));
            }
        }
        Basket basket = new Basket(List.copyOf(servable), body.budget());

        
        List<CompletableFuture<MatchOption>> jobs = strategies.stream()
                .map(s -> CompletableFuture.supplyAsync(() -> s.find(basket, offers), matchPool))
                .toList();
        List<MatchOption> options;
        try {
            options = jobs.stream().map(CompletableFuture::join)
                    .sorted(Comparator.comparing(MatchOption::type))
                    .toList();
        } catch (CompletionException e) {
            throw e.getCause() instanceof RuntimeException re ? re : e;
        }

        Long requestId = save(buyerId, body, options);
        int stalls = (int) offers.stream()
                .filter(o -> servable.stream().anyMatch(o::canServe))
                .map(StockOffer::sellerId).distinct().count();
        return new MatchResponse(requestId, options, unavailable, body.budget(), stalls,
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
    }

    @Override
    @Transactional(readOnly = true)
    public LastBasketResponse last(Long buyerId) {
        return requests.findFirstByBuyerIdOrderByIdDesc(buyerId)
                .map(LastBasketResponse::from)
                .orElseThrow(() -> ApiException.notFound("You have no previous basket yet"));
    }

    @Override
    @Transactional(readOnly = true)
    public AppearanceCount appearances(Long sellerId, LocalDate date) {
        return new AppearanceCount(sellerId, date, appearances.countBySellerIdAndAppearanceDate(sellerId, date));
    }

    
    private Long save(Long buyerId, MatchRequestBody body, List<MatchOption> options) {
        MatchRequest request = new MatchRequest(buyerId, body.budget());
        body.items().forEach(i -> request.addItem(i.produceId(), i.kg()));
        Long requestId = requests.save(request).getId();

        LocalDate today = LocalDate.now();
        List<StallAppearance> shown = new ArrayList<>();
        for (MatchOption option : options) {
            if (!option.possible()) {
                continue;
            }
            option.lines().stream().map(OptionLine::sellerId).distinct()
                    .forEach(seller -> shown.add(new StallAppearance(seller, requestId, option.type(), today)));
        }
        appearances.saveAll(shown);
        return requestId;
    }

    private static MatchResponse.UnavailableItem unavailable(Basket.Line line, List<StockOffer> offers) {
        List<StockOffer> forProduce = offers.stream().filter(o -> o.produceId().equals(line.produceId())).toList();
        if (forProduce.isEmpty()) {
            return new MatchResponse.UnavailableItem(line.produceId(), null, line.kg(),
                    "No seller has this today");
        }
        String name = forProduce.get(0).produceName();
        int most = forProduce.stream().mapToInt(StockOffer::qtyKg).max().orElse(0);
        String reason = most < line.kg()
                ? "No single stall has " + line.kg() + " kg of " + name + " today (most is " + most + " kg)"
                : line.kg() + " kg is below the minimum order at every stall that has " + name;
        return new MatchResponse.UnavailableItem(line.produceId(), name, line.kg(), reason);
    }

    private static void checkNoDuplicates(MatchRequestBody body) {
        Set<Long> seen = new HashSet<>();
        for (MatchRequestBody.Item item : body.items()) {
            if (!seen.add(item.produceId())) {
                throw ApiException.field("items", "Each produce can be in the basket only once");
            }
        }
    }
}
