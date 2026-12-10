package com.vidu3.baitap3.mapper;
import com.vidu3.baitap3.dto.UserDTO; import com.vidu3.baitap3.entity.User; import org.mapstruct.*;
@Mapper(componentModel="spring",unmappedTargetPolicy=ReportingPolicy.IGNORE) public interface UserMapper {
 @Mapping(target="roleName",source="role.name") @Mapping(target="password",ignore=true) UserDTO toDTO(User user);
 @Mapping(target="role",ignore=true) @Mapping(target="password",ignore=true) User toEntity(UserDTO dto);
}
