package com.pinmarket.security;
import com.pinmarket.repository.UserRepository; import org.springframework.security.core.userdetails.*; import org.springframework.stereotype.Service;
@Service public class UserDetailsServiceImpl implements UserDetailsService {
 private final UserRepository users; public UserDetailsServiceImpl(UserRepository users){this.users=users;}
 @Override public UserDetails loadUserByUsername(String emailOrId){var user=users.findByEmailIgnoreCase(emailOrId).or(()->users.findById(emailOrId)).orElseThrow(()->new UsernameNotFoundException("Invalid email or password"));return org.springframework.security.core.userdetails.User.withUsername(emailOrId).password(user.getPasswordHash()).disabled(!user.isEnabled()).authorities(user.getRoles().stream().map(r->"ROLE_"+r.getName()).toArray(String[]::new)).build();}
}
