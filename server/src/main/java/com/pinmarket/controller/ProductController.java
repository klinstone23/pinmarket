package com.pinmarket.controller;
import com.pinmarket.dto.ApiDtos.*;import com.pinmarket.service.ProductService;import jakarta.validation.Valid;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api") public class ProductController {
 private final ProductService products;public ProductController(ProductService p){products=p;}
 @GetMapping("/products") public PageDto<ProductDto> browse(@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="20") int limit,@RequestParam(required=false) String category,@RequestParam(required=false) String q){return products.browse(page,limit,category,q,false,null);}
 @GetMapping("/products/{id}") public ProductDto get(@PathVariable String id){return products.getPublic(id);}
 @PostMapping("/products") @PreAuthorize("hasAnyRole('SELLER','ADMIN','SUPER_ADMIN')") public ProductDto create(Authentication auth,@Valid @RequestBody ProductRequest req){return products.create(auth.getName(),hasAdminAccess(auth),req);}
 @PatchMapping("/products/{id}") @PreAuthorize("hasAnyRole('SELLER','ADMIN','SUPER_ADMIN')") public ProductDto update(Authentication auth,@PathVariable String id,@Valid @RequestBody ProductRequest req){return products.update(auth.getName(),hasAdminAccess(auth),id,req);}
 @DeleteMapping("/products/{id}") @PreAuthorize("hasAnyRole('SELLER','ADMIN','SUPER_ADMIN')") public void delete(Authentication auth,@PathVariable String id){products.delete(auth.getName(),hasAdminAccess(auth),id);}
 private boolean hasAdminAccess(Authentication a){return a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN")||x.getAuthority().equals("ROLE_SUPER_ADMIN"));}
}
