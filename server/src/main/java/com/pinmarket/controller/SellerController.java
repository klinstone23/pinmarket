package com.pinmarket.controller;
import com.pinmarket.dto.ApiDtos.*;import com.pinmarket.service.ProductService;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/seller") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('SELLER','ADMIN','SUPER_ADMIN')") public class SellerController {
 private final ProductService products;public SellerController(ProductService p){products=p;}
 @GetMapping("/products") public PageDto<ProductDto> products(Authentication a,@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="100") int limit){return products.browse(page,limit,null,null,false,a.getName());}
}
