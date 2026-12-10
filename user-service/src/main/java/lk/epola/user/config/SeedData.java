package lk.epola.user.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import lk.epola.user.model.Role;
import lk.epola.user.model.User;
import lk.epola.user.repository.UserRepository;

/**
 * Demo accounts, loaded once into an empty table.
 *
 * The order matters: on a fresh database the ids come out as 1 to 8, and
 * seller-service and listing-service seed data refer to the sellers by these
 * user ids (3 = Sunil Perera ... 8 = Saman Wijesinghe).
 */
@Component
public class SeedData implements CommandLineRunner {

    public static final String DEMO_PASSWORD = "Epola@123";

    private static final Logger log = LoggerFactory.getLogger(SeedData.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public SeedData(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) {
            return; // never touch real data
        }
        String hash = encoder.encode(DEMO_PASSWORD);

        // 1 and 2: buyers
        add(Role.BUYER, "Nimal Fernando", "nimal@epola.test", "0771000001", "Nimal Stores", hash);
        add(Role.BUYER, "Ayesha Perera", "greenleaf@epola.test", "0771000002", "Green Leaf Hotel", hash);

        // 3 to 6: stallholders, 7 and 8: farmers (their profiles are in seller-service)
        add(Role.SELLER, "Sunil Perera", "sunil@epola.test", "0712000003", null, hash);
        add(Role.SELLER, "Ruwan Bandara", "ruwan@epola.test", "0712000004", null, hash);
        add(Role.SELLER, "Chamari Silva", "chamari@epola.test", "0712000005", null, hash);
        add(Role.SELLER, "Dinesh Kumara", "dinesh@epola.test", "0712000006", null, hash);
        add(Role.SELLER, "Kamal Herath", "kamal@epola.test", "0712000007", "Kamal Farm", hash);
        add(Role.SELLER, "Saman Wijesinghe", "saman@epola.test", "0712000008", "Saman's Hill Farm", hash);

        log.info("Seeded {} demo users (password {})", users.count(), DEMO_PASSWORD);
    }

    private void add(Role role, String fullName, String email, String phone, String businessName, String hash) {
        users.save(new User(role, fullName, email, phone, hash, businessName));
    }
}