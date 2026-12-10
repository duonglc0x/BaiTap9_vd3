package com.vidu3.baitap3.dto;
import jakarta.validation.constraints.*; import lombok.Data;
@Data public class UserDTO {
 private Long id; @NotBlank @Size(max=50) private String username;
 @NotBlank @Email @Size(max=150) private String email;
 @NotBlank @Size(max=200) private String fullName;
 private boolean enabled; @NotBlank @Pattern(regexp="ROLE_USER|ROLE_ADMIN") private String roleName;
 private long productCount;
 @Size(max=72) private String password;
}
