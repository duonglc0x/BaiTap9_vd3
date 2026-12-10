package com.vidu3.baitap3.dto;
import jakarta.validation.constraints.*; import lombok.Data;
import java.math.BigDecimal;
@Data public class ProductDTO {
 private Long id; @NotBlank @Size(max=200) private String name;
 @Size(max=2000) private String description;
 @NotNull @DecimalMin("0.00") @Digits(integer=16,fraction=2) private BigDecimal price;
 private String imageUrl; private Long userId; private String username;
}
