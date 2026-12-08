package com.pinmarket.service;
import com.pinmarket.domain.*;import com.pinmarket.dto.ApiDtos.*;import com.pinmarket.repository.*;import jakarta.transaction.Transactional;import org.springframework.stereotype.Service;
@Service public class ProfileService {
 private final UserRepository users;private final RoleRepository roles;private final DtoMapper mapper;
 public ProfileService(UserRepository u,RoleRepository r,DtoMapper m){users=u;roles=r;mapper=m;}
 @Transactional public UserDto update(String id,ProfileRequest req){User user=users.findById(id).orElseThrow();user.setName(req.name().trim());boolean shopProvided=req.shopName()!=null&&!req.shopName().isBlank();boolean phoneProvided=req.whatsapp()!=null&&!req.whatsapp().isBlank();if(shopProvided||phoneProvided){if(!shopProvided||!phoneProvided)throw new IllegalArgumentException("Shop name and WhatsApp number must both be provided");if(user.getSeller()==null){user.setSeller(new SellerProfile(req.shopName().trim(),req.whatsapp()));user.addRole(roles.findByName("SELLER").orElseThrow());}else{user.getSeller().setShopName(req.shopName().trim());user.getSeller().setWhatsapp(req.whatsapp());}}return mapper.user(users.save(user));}
}
