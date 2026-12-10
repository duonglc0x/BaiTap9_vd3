package com.vidu3.baitap3.mapper;
import com.vidu3.baitap3.dto.ProductDTO; import com.vidu3.baitap3.entity.Product; import org.mapstruct.*;
@Mapper(componentModel="spring",unmappedTargetPolicy=ReportingPolicy.IGNORE) public interface ProductMapper {
 @Mapping(target="userId",source="user.id") @Mapping(target="username",source="user.username") ProductDTO toDTO(Product product);
 @Mapping(target="user",ignore=true) @Mapping(target="createdAt",ignore=true) Product toEntity(ProductDTO dto);
}
