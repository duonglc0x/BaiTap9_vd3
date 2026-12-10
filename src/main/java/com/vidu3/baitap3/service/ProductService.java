package com.vidu3.baitap3.service;
import com.vidu3.baitap3.dto.ProductDTO; import com.vidu3.baitap3.entity.*; import com.vidu3.baitap3.mapper.ProductMapper; import com.vidu3.baitap3.repository.*;
import lombok.RequiredArgsConstructor; import org.springframework.data.domain.*; import org.springframework.security.access.AccessDeniedException; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.multipart.MultipartFile;
@Service @RequiredArgsConstructor public class ProductService {
 private final ProductRepository products; private final UserRepository users; private final ProductMapper mapper; private final CloudinaryService cloud;
 @Transactional(readOnly=true) public Page<ProductDTO> search(String q,int page,int size){return products.search(q,PageRequest.of(Math.max(0,page),Math.max(1,Math.min(size,100)),Sort.by(Sort.Direction.DESC,"id"))).map(mapper::toDTO);}
 private Product owned(Long id,String username,boolean admin){Product p=products.findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm.")); if(!admin && !p.getUser().getUsername().equals(username)) throw new AccessDeniedException("Bạn không có quyền sửa sản phẩm này."); return p;}
 @Transactional(readOnly=true) public ProductDTO get(Long id,String username,boolean admin){return mapper.toDTO(owned(id,username,admin));}
 @Transactional public void save(Long id,ProductDTO dto,MultipartFile image,String username,boolean admin){
  Product p=id==null?new Product():owned(id,username,admin); if(id==null) p.setUser(users.findByUsername(username).orElseThrow());
  p.setName(dto.getName()); p.setDescription(dto.getDescription()); p.setPrice(dto.getPrice());
  if(image!=null && !image.isEmpty()){CloudinaryService.Image uploaded=cloud.upload(image); String old=p.getImagePublicId(); p.setImageUrl(uploaded.url()); p.setImagePublicId(uploaded.publicId()); if(old!=null) cloud.delete(old);}
  products.save(p);
 }
 @Transactional public void delete(Long id,String username,boolean admin){Product p=owned(id,username,admin); cloud.delete(p.getImagePublicId()); products.delete(p);}
 public long count(){return products.count();}
 public long countByUsername(String name){return users.findByUsername(name).map(u -> products.countByUserId(u.getId())).orElse(0L);}
}
