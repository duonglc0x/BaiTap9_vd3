package com.vidu3.baitap3.dto;
import jakarta.validation.constraints.*; import lombok.Data;
@Data public class RegisterDTO {
 @NotBlank @Size(max=50) private String username;
 @NotBlank @Email @Size(max=150) private String email;
 @NotBlank @Size(max=200) private String fullName;
 @NotBlank @Size(min=6,max=72) private String password;
 @NotBlank private String confirmPassword;
}
