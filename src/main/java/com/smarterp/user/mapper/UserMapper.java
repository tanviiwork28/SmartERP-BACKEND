package com.smarterp.user.mapper;

import com.smarterp.user.dto.UserResponse;
import com.smarterp.user.entity.User;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper: converts the {@link User} entity to its {@link UserResponse} DTO.
 * componentModel = "spring" makes the generated implementation a Spring bean
 * so it can be constructor-injected.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);
}
