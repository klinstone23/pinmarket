package com.pinmarket.controller;
import com.pinmarket.dto.ApiDtos.ProductDto;import com.pinmarket.service.SavedProductService;import java.util.*;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/saved") @PreAuthorize("hasRole('CUSTOMER')") public class SavedProductController {
 private final SavedProductService saved;public SavedProductController(SavedProductService s){saved=s;}
 @GetMapping public List<ProductDto> list(Authentication a){return saved.list(a.getName());}
 @PostMapping("/{productId}") public void save(Authentication a,@PathVariable String productId){saved.save(a.getName(),productId);}
 @DeleteMapping("/{productId}") public void remove(Authentication a,@PathVariable String productId){saved.remove(a.getName(),productId);}
}
