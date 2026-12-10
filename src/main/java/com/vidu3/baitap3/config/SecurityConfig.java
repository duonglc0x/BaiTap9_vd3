package com.vidu3.baitap3.config;
import com.vidu3.baitap3.repository.UserRepository;
import org.springframework.context.annotation.*; import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.security.web.SecurityFilterChain;
@Configuration public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean UserDetailsService userDetailsService(UserRepository users){return name -> users.findByUsername(name).map(u -> org.springframework.security.core.userdetails.User.withUsername(u.getUsername()).password(u.getPassword()).disabled(!u.isEnabled()).authorities(u.getRole().getName()).build()).orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản"));}
 @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
  return http.authorizeHttpRequests(a -> a.requestMatchers("/css/**","/login","/register","/verify-otp","/resend-register-otp","/forgot-password","/reset-password","/error").permitAll().requestMatchers("/users/**").hasRole("ADMIN").anyRequest().authenticated())
  .formLogin(f -> f.loginPage("/login").defaultSuccessUrl("/",true).permitAll()).logout(l -> l.logoutSuccessUrl("/login?logout")).build();
 }
}
