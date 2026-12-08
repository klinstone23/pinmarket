package com.pinmarket.repository;
import com.pinmarket.domain.Product; import java.util.*; import org.springframework.data.domain.*; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param;
public interface ProductRepository extends JpaRepository<Product,String> {
 @EntityGraph(attributePaths={"owner","owner.roles","owner.seller","category"})
 @Query("select distinct p from Product p join p.owner owner join p.category category left join owner.seller seller where (:published is null or p.published=:published) and (:ownerId is null or owner.id=:ownerId) and (:category is null or lower(category.name)=lower(:category)) and (:q is null or lower(p.name) like lower(concat('%',:q,'%')) or lower(p.description) like lower(concat('%',:q,'%')) or lower(owner.name) like lower(concat('%',:q,'%')) or lower(coalesce(seller.shopName,'')) like lower(concat('%',:q,'%')))")
 Page<Product> search(@Param("published") Boolean published,@Param("ownerId") String ownerId,@Param("category") String category,@Param("q") String q,Pageable pageable);
 @EntityGraph(attributePaths={"owner","owner.roles","owner.seller","category","images"}) Optional<Product> findWithDetailsById(String id);
 long countByPublishedTrue(); long countByOwner_Id(String ownerId);
}
