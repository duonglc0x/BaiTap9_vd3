package com.vidu3.baitap3.service;
import com.vidu3.baitap3.entity.OtpToken; import com.vidu3.baitap3.repository.OtpTokenRepository;
import lombok.RequiredArgsConstructor; import org.springframework.mail.SimpleMailMessage; import org.springframework.mail.javamail.JavaMailSender; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom; import java.time.LocalDateTime;
@Service @RequiredArgsConstructor public class OtpService {
 private final OtpTokenRepository tokens; private final PasswordEncoder encoder; private final JavaMailSender mail; private final SecureRandom random=new SecureRandom();
 @Transactional public void send(String email,String type){
  tokens.deleteByEmailAndType(email,type); tokens.flush(); String code="%06d".formatted(random.nextInt(1000000));
  OtpToken token=new OtpToken(); token.setEmail(email); token.setType(type); token.setOtpHash(encoder.encode(code)); token.setExpiresAt(LocalDateTime.now().plusMinutes(5)); tokens.save(token);
  SimpleMailMessage message=new SimpleMailMessage(); message.setTo(email); message.setSubject("Mã xác nhận Shop"); message.setText("Mã OTP của bạn: "+code+". Mã có hiệu lực 5 phút và chỉ dùng một lần."); mail.send(message);
 }
 @Transactional public boolean verify(String email,String type,String code){
  OtpToken t=tokens.findTopByEmailAndTypeAndUsedFalseOrderByCreatedAtDesc(email,type).orElse(null);
  if(t==null || !t.getExpiresAt().isAfter(LocalDateTime.now()) || t.getAttempts()>=5) return false;
  t.setAttempts(t.getAttempts()+1); if(!encoder.matches(code,t.getOtpHash())) return false; t.setUsed(true); return true;
 }
}
