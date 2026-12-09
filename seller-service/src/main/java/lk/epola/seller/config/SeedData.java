package lk.epola.seller.config;

import lk.epola.seller.model.Farmer;
import lk.epola.seller.model.Stallholder;
import lk.epola.seller.repository.SellerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Six demo sellers (4 stallholders, 2 farmers), loaded once into an empty
 * database. userId values 3..8 match the seed users in user-service.
 */
@Component
public class SeedData implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedData.class);

    private final SellerRepository sellers;

    public SeedData(SellerRepository sellers) {
        this.sellers = sellers;
    }

    @Override
    public void run(String... args) {
        if (sellers.count() > 0) {
            return;
        }
        sellers.save(new Stallholder(3L, "Sunil Perera", "0712000003",
                "Wholesale vegetables since 2012. Bulk orders over 100 kg packed in crates.", "B-12", "B"));
        sellers.save(new Stallholder(4L, "Ruwan Bandara", "0712000004",
                "Fresh beans, carrots and up-country vegetables every morning.", "A-05", "A"));
        sellers.save(new Stallholder(5L, "Chamari Silva", "0712000005",
                "One-stop stall: most vegetables in one place for hotels and restaurants.", "C-03", "C"));
        sellers.save(new Stallholder(6L, "Dinesh Kumara", "0712000006",
                "Onions, potatoes and fruit at wholesale prices.", "D-02", "D"));
        sellers.save(new Farmer(7L, "Kamal Farm", "0712000007",
                "Harvested this morning in Galewela. Packed in 20 kg crates. "
                        + "Bulk buyers over 100 kg can collect from the stall back gate.", "Galewela", "3 acres"));
        sellers.save(new Farmer(8L, "Saman's Hill Farm", "0712000008",
                "Up-country carrots, leeks and potatoes straight from the farm.", "Nuwara Eliya", "5 acres"));
        log.info("Seeded {} demo sellers", sellers.count());
    }
}