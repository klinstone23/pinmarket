package com.pinmarket.repository;

import com.pinmarket.domain.Story;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoryRepository extends JpaRepository<Story, String> {
    @EntityGraph(attributePaths = {"seller", "seller.seller"})
    List<Story> findByExpiresAtAfterOrderByCreatedAtAsc(Instant now);

    @EntityGraph(attributePaths = {"seller", "seller.seller"})
    Optional<Story> findWithSellerByIdAndExpiresAtAfter(String id, Instant now);

    List<Story> findByExpiresAtBefore(Instant now);

    long countBySeller_IdAndExpiresAtAfter(String sellerId, Instant now);

    List<Story> findTop100ByExpiresAtBeforeOrderByExpiresAtAsc(Instant now);
}
