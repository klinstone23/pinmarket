package com.pinmarket.repository;

import com.pinmarket.domain.SellerFollow;
import com.pinmarket.domain.SellerFollowId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SellerFollowRepository
        extends JpaRepository<SellerFollow, SellerFollowId> {

    boolean existsByFollower_IdAndSeller_Id(String followerId, String sellerId);

    Optional<SellerFollow> findByFollower_IdAndSeller_Id(
        String followerId, String sellerId
    );

    @EntityGraph(attributePaths = {"follower"})
    List<SellerFollow> findBySeller_IdOrderByCreatedAtDesc(String sellerId);

    List<SellerFollow> findByFollower_IdOrderByCreatedAtDesc(String followerId);

    long countBySeller_Id(String sellerId);
}
