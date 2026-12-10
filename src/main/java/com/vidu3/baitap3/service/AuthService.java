package com.vidu3.baitap3.service;
import com.vidu3.baitap3.dto.RegisterDTO; import com.vidu3.baitap3.entity.User; import com.vidu3.baitap3.repository.*;
import lombok.RequiredArgsConstructor; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
@Service @RequiredArgsConstructor public class AuthService {
 private final UserRepository users; private final RoleRepository roles; private final PasswordEncoder encoder; private final OtpService otp;
 @Transactional public void register(RegisterDTO dto){
  if(users.existsByUsername(dto.getUsername())) throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
  if(users.existsByEmail(dto.getEmail())) throw new IllegalArgumentException("Email đã tồn tại.");
  if(!dto.getPassword().equals(dto.getConfirmPassword())) throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
  User u=new User(); u.setUsername(dto.getUsername()); u.setEmail(dto.getEmail()); u.setFullName(dto.getFullName()); u.setPassword(encoder.encode(dto.getPassword())); u.setRole(roles.findByName("ROLE_USER").orElseThrow()); users.save(u); otp.send(u.getEmail(),"REGISTER");
 }
 @Transactional public boolean activate(String email,String code){ User u=users.findByEmail(email).orElse(null); if(u==null || u.isEnabled() || !otp.verify(email,"REGISTER",code)) return false; u.setEnabled(true); return true; }
 public void resend(String email){users.findByEmail(email).filter(u -> !u.isEnabled()).ifPresent(u -> otp.send(u.getEmail(),"REGISTER"));}
 public void forgot(String email){users.findByEmail(email).filter(User::isEnabled).ifPresent(u -> otp.send(u.getEmail(),"RESET_PASSWORD"));}
 @Transactional public boolean reset(String email,String code,String password){User u=users.findByEmail(email).filter(User::isEnabled).orElse(null); if(u==null || !otp.verify(email,"RESET_PASSWORD",code)) return false; u.setPassword(encoder.encode(password)); return true;}
}
