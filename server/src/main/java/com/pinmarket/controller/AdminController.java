package com.pinmarket.controller;
import com.pinmarket.dto.ApiDtos.*;import com.pinmarket.repository.*;import com.pinmarket.service.*;import java.util.*;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/admin") @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')") public class AdminController {
 private final UserRepository users;private final ProductRepository products;private final ProductService service;private final UserManagementService userManagement;
 public AdminController(UserRepository u,ProductRepository p,ProductService s,UserManagementService um){users=u;products=p;service=s;userManagement=um;}
 @GetMapping public Map<String,String> authorized(){return Map.of("status","authorized");}
 @GetMapping("/dashboard") public DashboardDto dashboard(){var page=service.browse(1,100,null,null,true,null);Map<String,Long> stats=new LinkedHashMap<>();stats.put("users",users.count());stats.put("customers",users.countByRoles_Name("CUSTOMER"));stats.put("sellers",users.countByRoles_Name("SELLER"));stats.put("products",products.count());stats.put("publishedProducts",products.countByPublishedTrue());return new DashboardDto(stats,page.items());}
 @GetMapping("/users") public List<UserDto> users(){return userManagement.list();}
 @PutMapping("/users/{id}/role") public UserDto setRole(org.springframework.security.core.Authentication auth,@PathVariable String id,@jakarta.validation.Valid @RequestBody AdminRoleRequest request){return userManagement.setRole(id,request,auth.getName());}
}
