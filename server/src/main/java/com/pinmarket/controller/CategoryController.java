package com.pinmarket.controller;
import com.pinmarket.dto.ApiDtos.CategoryDto;import com.pinmarket.service.CategoryService;import java.util.*;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/categories") public class CategoryController {
 private final CategoryService categories;public CategoryController(CategoryService c){categories=c;}
 @GetMapping public List<CategoryDto> list(){return categories.list();}
 @PostMapping @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')") public CategoryDto create(@RequestBody Map<String,String> body){return categories.create(body.get("name"));}
 @DeleteMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')") public void delete(@PathVariable String id){categories.delete(id);}
}
