package com.pinmarket.controller;
import com.pinmarket.dto.ApiDtos.*;import com.pinmarket.service.ProfileService;import jakarta.validation.Valid;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/profile") public class ProfileController {
 private final ProfileService profiles;public ProfileController(ProfileService p){profiles=p;}
 @PutMapping public UserDto update(Authentication auth,@Valid @RequestBody ProfileRequest request){return profiles.update(auth.getName(),request);}
}
