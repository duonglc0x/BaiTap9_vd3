package com.vidu3.baitap3.service;
import com.cloudinary.Cloudinary; import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.web.multipart.MultipartFile; import java.util.Map;
@Service @RequiredArgsConstructor public class CloudinaryService {
 private final Cloudinary cloudinary;
 public record Image(String url,String publicId) {}
 public Image upload(MultipartFile file){
  if(file.getContentType()==null || !file.getContentType().startsWith("image/")) throw new IllegalArgumentException("Chỉ chấp nhận ảnh.");
  try {Map<?,?> r=cloudinary.uploader().upload(file.getBytes(),Map.of("folder","shop/products","resource_type","image")); return new Image((String)r.get("secure_url"),(String)r.get("public_id"));} catch(Exception e){throw new IllegalStateException("Không thể tải ảnh lên Cloudinary.",e);}
 }
 public void delete(String id){if(id==null || id.isBlank()) return; try {cloudinary.uploader().destroy(id,Map.of("resource_type","image"));} catch(Exception e){throw new IllegalStateException("Không thể xóa ảnh trên Cloudinary.",e);}}
}
