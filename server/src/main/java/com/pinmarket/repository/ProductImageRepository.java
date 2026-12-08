package com.pinmarket.repository;
import com.pinmarket.domain.ProductImage; import java.util.*; import org.springframework.data.jpa.repository.JpaRepository;
public interface ProductImageRepository extends JpaRepository<ProductImage,String>{List<ProductImage> findByIdIn(Collection<String> ids);}
