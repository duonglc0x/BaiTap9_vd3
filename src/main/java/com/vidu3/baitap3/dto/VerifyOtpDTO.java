package com.vidu3.baitap3.dto;
import jakarta.validation.constraints.*; import lombok.Data;
@Data public class VerifyOtpDTO { @NotBlank @Email private String email; @NotBlank @Pattern(regexp="[0-9]{6}") private String otp; }
