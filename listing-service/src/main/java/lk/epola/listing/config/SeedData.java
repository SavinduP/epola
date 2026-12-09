package lk.epola.listing.config;

import lk.epola.listing.model.Listing;
import lk.epola.listing.model.Produce;
import lk.epola.listing.model.ProduceCategory;
import lk.epola.listing.repository.ListingRepository;
import lk.epola.listing.repository.ProduceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class SeedData implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedData.class);

    private static final List<String[]> CATALOG = List.of(
            new String[]{"Tomato", "VEGETABLES", "tomato"},
            new String[]{"Carrot", "VEGETABLES", "carrot"},
            new String[]{"Beans", "VEGETABLES", "beans"},
            new String[]{"Pumpkin", "VEGETABLES", "pumpkin"},
            new String[]{"Cabbage", "VEGETABLES", "cabbage"},
            new String[]{"Big onion", "VEGETABLES", "onion"},
            new String[]{"Green chilli", "VEGETABLES", "chilli"},
            new String[]{"Potato", "VEGETABLES", "potato"},
            new String[]{"Leeks", "VEGETABLES", "leeks"},
            new String[]{"Brinjal", "VEGETABLES", "brinjal"},
            new String[]{"Okra", "VEGETABLES", "okra"},
            new String[]{"Cucumber", "VEGETABLES", "cucumber"},
            new String[]{"Banana", "FRUITS", "banana"},
            new String[]{"Papaya", "FRUITS", "papaya"},
            new String[]{"Lime", "FRUITS", "lime"});

    private record SeedSeller(long userId, String name, String stallCode, String label) {
    }

    private static final SeedSeller SUNIL = new SeedSeller(3, "Sunil Perera", "B-12", "Stall B-12 · Zone B");
    private static final SeedSeller RUWAN = new SeedSeller(4, "Ruwan Bandara", "A-05", "Stall A-05 · Zone A");
    private static final SeedSeller CHAMARI = new SeedSeller(5, "Chamari Silva", "C-03", "Stall C-03 · Zone C");
    private static final SeedSeller DINESH = new SeedSeller(6, "Dinesh Kumara", "D-02", "Stall D-02 · Zone D");
    private static final SeedSeller KAMAL = new SeedSeller(7, "Kamal Farm", null, "Farmer · Galewela");
    private static final SeedSeller SAMAN = new SeedSeller(8, "Saman's Hill Farm", null, "Farmer · Nuwara Eliya");

    private final ProduceRepository produceRepo;
    private final ListingRepository listingRepo;

    public SeedData(ProduceRepository produceRepo, ListingRepository listingRepo) {
        this.produceRepo = produceRepo;
        this.listingRepo = listingRepo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (produceRepo.count() == 0) {
            CATALOG.forEach(c -> produceRepo.save(new Produce(c[0], ProduceCategory.valueOf(c[1]), c[2])));
            log.info("Seeded {} produce items", produceRepo.count());
        }
        LocalDate today = LocalDate.now();
        if (listingRepo.countByMarketDate(today) > 0) {
            return;
        }
        Map<String, Produce> p = produceRepo.findAll().stream()
                .collect(Collectors.toMap(Produce::getName, Function.identity()));

        add(SUNIL, p.get("Tomato"), "Firm, grade A", 190, 400, 10, today);
        add(SUNIL, p.get("Carrot"), "Up-country, washed", 245, 150, 10, today);
        add(SUNIL, p.get("Cabbage"), "Large heads", 120, 300, 20, today);
        add(SUNIL, p.get("Pumpkin"), null, 95, 250, 20, today);
        add(SUNIL, p.get("Leeks"), null, 230, 80, 10, today);

        add(RUWAN, p.get("Carrot"), "Grade A", 235, 200, 10, today);
        add(RUWAN, p.get("Beans"), "Fresh, tender", 310, 120, 5, today);
        add(RUWAN, p.get("Brinjal"), null, 170, 90, 5, today);
        add(RUWAN, p.get("Okra"), null, 200, 60, 5, today);
        add(RUWAN, p.get("Green chilli"), "Hot", 380, 40, 2, today);

        add(CHAMARI, p.get("Tomato"), "Mixed sizes", 200, 300, 10, today);
        add(CHAMARI, p.get("Carrot"), null, 250, 150, 10, today);
        add(CHAMARI, p.get("Beans"), null, 330, 100, 5, today);
        add(CHAMARI, p.get("Potato"), "Welimada", 260, 200, 10, today);
        add(CHAMARI, p.get("Big onion"), "Imported", 210, 250, 10, today);
        add(CHAMARI, p.get("Cucumber"), null, 110, 80, 5, today);

        add(DINESH, p.get("Beans"), null, 300, 60, 10, today);
        add(DINESH, p.get("Big onion"), "Local, dry", 205, 400, 25, today);
        add(DINESH, p.get("Potato"), null, 255, 300, 25, today);
        add(DINESH, p.get("Lime"), null, 420, 30, 2, today);
        add(DINESH, p.get("Papaya"), "Red lady", 150, 120, 10, today);

        add(KAMAL, p.get("Tomato"), "Firm, grade A", 180, 250, 20, today);
        add(KAMAL, p.get("Banana"), "Ambul", 140, 200, 10, today);
        add(KAMAL, p.get("Papaya"), null, 145, 100, 10, today);
        add(KAMAL, p.get("Pumpkin"), null, 90, 300, 25, today);
        add(KAMAL, p.get("Green chilli"), null, 370, 50, 5, today);

        add(SAMAN, p.get("Carrot"), "Straight from the farm", 238, 300, 20, today);
        add(SAMAN, p.get("Leeks"), null, 220, 150, 10, today);
        add(SAMAN, p.get("Potato"), null, 250, 400, 25, today);
        add(SAMAN, p.get("Cabbage"), null, 115, 200, 20, today);
        add(SAMAN, p.get("Beans"), null, 320, 40, 10, today);

        log.info("Seeded {} listings for {}", listingRepo.countByMarketDate(today), today);
    }

    private void add(SeedSeller s, Produce produce, String note, int price, int qty, int minOrder, LocalDate day) {
        listingRepo.save(new Listing(s.userId(), s.name(), s.stallCode(), s.label(), produce, note,
                BigDecimal.valueOf(price), qty, minOrder, day));
    }
}
