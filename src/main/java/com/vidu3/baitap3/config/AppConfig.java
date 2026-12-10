package com.vidu3.baitap3.config;
import com.cloudinary.Cloudinary; import com.vidu3.baitap3.entity.Role; import com.vidu3.baitap3.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Value; import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.*; import java.util.Map;
@Configuration public class AppConfig {
 @Bean Cloudinary cloudinary(@Value("${cloudinary.cloud-name:}") String name,@Value("${cloudinary.api-key:}") String key,@Value("${cloudinary.api-secret:}") String secret){return new Cloudinary(Map.of("cloud_name",name,"api_key",key,"api_secret",secret,"secure",true));}
 @Bean CommandLineRunner roles(RoleRepository roles){return args -> {for(String name: new String[]{"ROLE_USER","ROLE_ADMIN"}) if(roles.findByName(name).isEmpty()) roles.save(new Role(name));};}
}
