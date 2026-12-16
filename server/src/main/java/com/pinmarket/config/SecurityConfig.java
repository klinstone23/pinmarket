package com.pinmarket.config;
import com.pinmarket.security.JwtAuthenticationFilter; import java.util.*; import org.springframework.beans.factory.annotation.Value; import org.springframework.context.annotation.*; import org.springframework.http.HttpMethod; import org.springframework.security.authentication.*; import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity; import org.springframework.security.config.annotation.web.builders.HttpSecurity; import org.springframework.security.config.http.SessionCreationPolicy; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.security.web.SecurityFilterChain; import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; import org.springframework.web.cors.*;
@Configuration @EnableMethodSecurity
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder(12);}
 @Bean AuthenticationManager authenticationManager(org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration c)throws Exception{return c.getAuthenticationManager();}
 @Bean SecurityFilterChain security(HttpSecurity http,JwtAuthenticationFilter jwt)throws Exception{return http.csrf(c->c.disable()).cors(c->{}).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).exceptionHandling(e->e
 .authenticationEntryPoint((req,res,error)->{
  res.setStatus(401);
  res.setContentType("application/json");
  res.setCharacterEncoding("UTF-8");
  res.getWriter().write("{\"error\":\"Please sign in to continue.\",\"code\":\"AUTHENTICATION_REQUIRED\"}");
 })
 .accessDeniedHandler((req,res,error)->{
  res.setStatus(403);
  res.setContentType("application/json");
  res.setCharacterEncoding("UTF-8");
  res.getWriter().write("{\"error\":\"You do not have permission to access this section.\",\"code\":\"ACCESS_DENIED\"}");
 })).authorizeHttpRequests(a->a.requestMatchers(HttpMethod.GET,"/api/health","/actuator/health/**","/api/products","/api/products/*","/api/categories","/api/uploads/*","/api/boutiques","/api/boutiques/*").permitAll().requestMatchers("/api/auth/register","/api/auth/login").permitAll().anyRequest().authenticated()).addFilterBefore(jwt,UsernamePasswordAuthenticationFilter.class).build();}
 @Bean CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.allowed-origins}") String origins){CorsConfiguration config=new CorsConfiguration();config.setAllowedOrigins(Arrays.stream(origins.split(",")).map(String::trim).filter(s->!s.isBlank()).toList());config.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));config.setAllowedHeaders(List.of("Authorization","Content-Type"));config.setAllowCredentials(false);UrlBasedCorsConfigurationSource source=new UrlBasedCorsConfigurationSource();source.registerCorsConfiguration("/**",config);return source;}
}
