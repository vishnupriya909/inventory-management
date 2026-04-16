package com.inventorymanagement.userservice.mapper;

import com.inventorymanagement.userservice.dto.response.UserResponse;
import com.inventorymanagement.userservice.entity.User;
import org.mapstruct.*;

@Mapper(
    componentModel = "spring",
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserMapper {

    UserResponse toResponse(User user);
}
