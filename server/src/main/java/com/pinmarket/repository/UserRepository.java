package com.pinmarket.repository;

import com.pinmarket.domain.User;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User,String> {
    Optional<User> findByEmailIgnoreCase(String email);

    @Query("select distinct u from User u join u.roles r where r.name='CUSTOMER'")
    List<User> findAllCustomers();

    long countByRoles_Name(String name);

    @Query("select u from User u join fetch u.seller s where u.enabled = true order by s.shopName asc")
    List<User> findAllEnabledSellerProfiles();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :id")
    Optional<User> findByIdForUpdate(@Param("id") String id);
}
