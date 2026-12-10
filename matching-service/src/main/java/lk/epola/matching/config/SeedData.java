package lk.epola.matching.config;

import lk.epola.matching.model.MatchRequest;
import lk.epola.matching.repository.MatchRequestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;


@Component
public class SeedData implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedData.class);

    private final MatchRequestRepository requests;

    public SeedData(MatchRequestRepository requests) {
        this.requests = requests;
    }

    @Override
    public void run(String... args) {
        if (requests.count() > 0) {
            return;
        }
        MatchRequest last = new MatchRequest(1L, BigDecimal.valueOf(45_000));
        last.addItem(1L, 100);
        last.addItem(2L, 50);
        last.addItem(3L, 30);
        requests.save(last);
        log.info("Seeded last basket for buyer 1");
    }
}
