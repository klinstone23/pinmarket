package com.pinmarket.service;
import com.pinmarket.dto.ApiDtos.ProductDto;import com.pinmarket.repository.ProductRepository;import java.util.*;import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
@Service public class SavedProductService {
 private final JdbcTemplate jdbc;private final ProductRepository products;private final DtoMapper mapper;
 public SavedProductService(JdbcTemplate j,ProductRepository p,DtoMapper m){jdbc=j;products=p;mapper=m;}
 @Transactional(readOnly=true) public List<ProductDto> list(String userId){return jdbc.query("SELECT product_id FROM saved_products WHERE user_id=? ORDER BY created_at DESC",(rs,n)->rs.getString(1),userId).stream().map(id->products.findWithDetailsById(id).filter(p->p.isPublished()).map(mapper::product).orElse(null)).filter(Objects::nonNull).toList();}
 @Transactional public void save(String userId,String productId){var p=products.findById(productId).orElseThrow(()->new NoSuchElementException("Product not found"));if(!p.isPublished())throw new NoSuchElementException("Product not found");JdbcInsertIgnore.execute(
   jdbc,
   "INSERT IGNORE INTO saved_products(user_id,product_id) VALUES (?,?)",
   "INSERT INTO saved_products(user_id,product_id) VALUES (?,?) ON CONFLICT (user_id,product_id) DO NOTHING",
   userId, productId
  );}
 @Transactional public void remove(String userId,String productId){jdbc.update("DELETE FROM saved_products WHERE user_id=? AND product_id=?",userId,productId);}
}
