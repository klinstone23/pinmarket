package com.pinmarket.repository;
import com.pinmarket.domain.User; import java.util.*; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param;
public interface UserRepository extends JpaRepository<User,String> {
 Optional<User> findByEmailIgnoreCase(String email);
 @Query("select distinct u from User u join u.roles r where r.name='CUSTOMER'") List<User> findAllCustomers();
 long countByRoles_Name(String name);
}
