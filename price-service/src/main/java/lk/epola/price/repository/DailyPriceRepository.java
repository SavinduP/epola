package lk.epola.price.repository;

import lk.epola.price.model.DailyPrice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DailyPriceRepository extends JpaRepository<DailyPrice, Long> {

    List<DailyPrice> findByMarketDate(LocalDate marketDate);

    List<DailyPrice> findByProduceIdAndMarketDateBetweenOrderByMarketDateAsc(Long produceId, LocalDate from,
                                                                            LocalDate to);

    boolean existsByProduceIdAndMarketDate(Long produceId, LocalDate marketDate);
}
