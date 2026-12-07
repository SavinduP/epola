package lk.epola.matching.repository;

import lk.epola.matching.model.StallAppearance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface StallAppearanceRepository extends JpaRepository<StallAppearance, Long> {

    long countBySellerIdAndAppearanceDate(Long sellerId, LocalDate appearanceDate);
}
