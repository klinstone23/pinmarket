package com.pinmarket.repository;
import com.pinmarket.domain.Category; import java.util.*; import org.springframework.data.jpa.repository.JpaRepository;
public interface CategoryRepository extends JpaRepository<Category,String>{Optional<Category> findByNameIgnoreCase(String name);}
