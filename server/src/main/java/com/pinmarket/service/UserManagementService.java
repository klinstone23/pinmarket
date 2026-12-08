package com.pinmarket.service;
import com.pinmarket.domain.*;import com.pinmarket.dto.ApiDtos.*;import com.pinmarket.repository.*;import java.util.*;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
@Service public class UserManagementService {
 private final UserRepository users;private final RoleRepository roles;private final DtoMapper mapper;
 public UserManagementService(UserRepository u,RoleRepository r,DtoMapper m){users=u;roles=r;mapper=m;}
 @Transactional public UserDto setRole(String id,AdminRoleRequest req){User user=users.findById(id).orElseThrow(()->new NoSuchElementException("User not found"));String role=req.role();if("SELLER".equals(role)){if(req.shopName()==null||req.shopName().isBlank()||req.whatsapp()==null||req.whatsapp().isBlank())throw new IllegalArgumentException("Seller role requires shop name and WhatsApp");if(user.getSeller()==null)user.setSeller(new SellerProfile(req.shopName().trim(),req.whatsapp()));else{user.getSeller().setShopName(req.shopName().trim());user.getSeller().setWhatsapp(req.whatsapp());}}else user.setSeller(null);user.getRoles().clear();user.addRole(roles.findByName(role).orElseThrow());return mapper.user(users.save(user));}
 @Transactional(readOnly=true) public List<UserDto> list(){return users.findAll().stream().map(mapper::user).toList();}
}
