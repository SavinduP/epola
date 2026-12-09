package lk.epola.matching.repository;

import lk.epola.matching.model.MatchRequest;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MatchRequestRepository extends JpaRepository<MatchRequest, Long> {

    @EntityGraph(attributePaths = "items")
    Optional<MatchRequest> findFirstByBuyerIdOrderByIdDesc(Long buyerId);
}
