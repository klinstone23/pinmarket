package com.pinmarket.controller;
import com.pinmarket.dto.ApiDtos.*;import com.pinmarket.repository.UserRepository;import com.pinmarket.service.*;import jakarta.validation.Valid;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth") public class AuthController {
 private final AuthService auth;private final UserRepository users;private final DtoMapper mapper;
 public AuthController(AuthService a,UserRepository u,DtoMapper m){auth=a;users=u;mapper=m;}
 @PostMapping("/register") public AuthResponse register(@Valid @RequestBody RegisterRequest request){return auth.register(request);}
 @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest request){return auth.login(request);}
 @GetMapping("/me") public UserDto me(Authentication auth){return mapper.user(users.findById(auth.getName()).orElseThrow());}
}
