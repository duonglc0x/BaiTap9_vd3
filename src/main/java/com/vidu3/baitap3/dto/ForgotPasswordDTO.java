package com.vidu3.baitap3.dto;
import jakarta.validation.constraints.*; import lombok.Data;
@Data public class ForgotPasswordDTO { @NotBlank @Email private String email; }
