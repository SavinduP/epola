package lk.epola.seller.repository;

import lk.epola.seller.model.Stallholder;
import org.springframework.data.jpa.repository.JpaRepository;

/** Stallholder-only queries (stall code lives on the subclass). */
public interface StallholderRepository extends JpaRepository<Stallholder, Long> {

    boolean existsByStallCode(String stallCode);
}