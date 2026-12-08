package com.pinmarket.controller;
import com.pinmarket.dto.ApiDtos.*;import com.pinmarket.service.ProductService;import jakarta.validation.Valid;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api") public class ProductController {
 private final ProductService products;public ProductController(ProductService p){products=p;}
 @GetMapping("/products") public PageDto<ProductDto> browse(@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="20") int limit,@RequestParam(required=false) String category,@RequestParam(required=false) String q){return products.browse(page,limit,category,q,false,null);}
 @GetMapping("/products/{id}") public ProductDto get(@PathVariable String id){return products.getPublic(id);}
 @PostMapping("/products") @PreAuthorize("hasAnyRole('SELLER','ADMIN')") public ProductDto create(Authentication auth,@Valid @RequestBody ProductRequest req){return products.create(auth.getName(),has(auth,"ADMIN"),req);}
 @PatchMapping("/products/{id}") @PreAuthorize("hasAnyRole('SELLER','ADMIN')") public ProductDto update(Authentication auth,@PathVariable String id,@Valid @RequestBody ProductRequest req){return products.update(auth.getName(),has(auth,"ADMIN"),id,req);}
 @DeleteMapping("/products/{id}") @PreAuthorize("hasAnyRole('SELLER','ADMIN')") public void delete(Authentication auth,@PathVariable String id){products.delete(auth.getName(),has(auth,"ADMIN"),id);}
 private boolean has(Authentication a,String role){return a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_"+role));}
}
