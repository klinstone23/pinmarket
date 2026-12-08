package com.pinmarket.service;
import com.pinmarket.domain.Category;import com.pinmarket.dto.ApiDtos.CategoryDto;import com.pinmarket.repository.CategoryRepository;import java.util.*;import org.springframework.data.domain.Sort;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
@Service public class CategoryService {
 private final CategoryRepository categories;public CategoryService(CategoryRepository c){categories=c;}
 @Transactional(readOnly=true) public List<CategoryDto> list(){return categories.findAll(Sort.by("name")).stream().map(c->new CategoryDto(c.getId(),c.getName())).toList();}
 @Transactional public CategoryDto create(String name){if(name==null||name.isBlank()||name.length()>80)throw new IllegalArgumentException("Category name is required");Category c=categories.save(new Category(name.trim()));return new CategoryDto(c.getId(),c.getName());}
 @Transactional public void delete(String id){categories.delete(categories.findById(id).orElseThrow(()->new NoSuchElementException("Category not found")));}
}
