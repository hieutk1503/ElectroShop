package com.electroshop.dto.mapper;

import com.electroshop.dto.response.UserResponse;
import com.electroshop.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface UserMapper {

    @Mapping(target = "role", expression = "java(user.getRole().name())")
    UserResponse toResponse(User user);
}
