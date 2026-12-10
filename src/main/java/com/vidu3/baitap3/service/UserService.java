package com.vidu3.baitap3.service;
import com.vidu3.baitap3.dto.UserDTO; import com.vidu3.baitap3.entity.User; import com.vidu3.baitap3.mapper.UserMapper; import com.vidu3.baitap3.repository.*;
import lombok.RequiredArgsConstructor; import org.springframework.data.domain.*; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
@Service @RequiredArgsConstructor public class UserService {
 private final UserRepository users; private final ProductRepository products; private final RoleRepository roles; private final UserMapper mapper; private final PasswordEncoder encoder;
 @Transactional(readOnly=true) public Page<UserDTO> search(String q,int page,int size){return users.search(q,PageRequest.of(Math.max(0,page),Math.max(1,Math.min(size,100)),Sort.by(Sort.Direction.DESC,"id"))).map(u -> {UserDTO d=mapper.toDTO(u); d.setProductCount(products.countByUserId(u.getId())); return d;});}
 @Transactional(readOnly=true) public UserDTO get(Long id){return mapper.toDTO(users.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng.")));}
 @Transactional public void save(Long id,UserDTO d){
  User u=id==null?new User():users.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng."));
  users.findByUsername(d.getUsername()).filter(x -> !x.getId().equals(id)).ifPresent(x -> {throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");});
  users.findByEmail(d.getEmail()).filter(x -> !x.getId().equals(id)).ifPresent(x -> {throw new IllegalArgumentException("Email đã tồn tại.");});
  if(id==null && (d.getPassword()==null || d.getPassword().length()<6)) throw new IllegalArgumentException("Mật khẩu cần ít nhất 6 ký tự.");
  u.setUsername(d.getUsername()); u.setEmail(d.getEmail()); u.setFullName(d.getFullName()); u.setEnabled(d.isEnabled()); u.setRole(roles.findByName(d.getRoleName()).orElseThrow(() -> new IllegalArgumentException("Vai trò không hợp lệ.")));
  if(d.getPassword()!=null && !d.getPassword().isBlank()){if(d.getPassword().length()<6) throw new IllegalArgumentException("Mật khẩu cần ít nhất 6 ký tự."); u.setPassword(encoder.encode(d.getPassword()));} users.save(u);
 }
 @Transactional public void delete(Long id){if(products.countByUserId(id)>0) throw new IllegalArgumentException("Hãy xóa sản phẩm của người dùng trước."); User u=users.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng.")); users.delete(u);}
 public long count(){return users.count();}
}
