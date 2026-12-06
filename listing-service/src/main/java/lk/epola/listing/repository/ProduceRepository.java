package lk.epola.listing.repository;

import lk.epola.listing.model.Produce;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProduceRepository extends JpaRepository<Produce, Long> {

    List<Produce> findAllByOrderByNameAsc();
}
