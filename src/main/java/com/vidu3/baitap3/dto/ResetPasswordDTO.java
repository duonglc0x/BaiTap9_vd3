package com.vidu3.baitap3.dto;
import jakarta.validation.constraints.*; import lombok.Data;
@Data public class ResetPasswordDTO { @NotBlank @Email private String email; @NotBlank @Pattern(regexp="[0-9]{6}") private String otp; @NotBlank @Size(min=6,max=72) private String password; @NotBlank private String confirmPassword; }
