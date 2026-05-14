package com.electroshop.dto.mapper;

import com.electroshop.dto.response.UserResponse;
import com.electroshop.entity.User;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-14T08:16:10+0700",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.19 (Microsoft)"
)
public class UserMapperImpl implements UserMapper {

    @Override
    public UserResponse toResponse(User user) {
        if ( user == null ) {
            return null;
        }

        UserResponse.UserResponseBuilder userResponse = UserResponse.builder();

        userResponse.id( user.getId() );
        userResponse.email( user.getEmail() );
        userResponse.fullName( user.getFullName() );
        userResponse.phone( user.getPhone() );
        userResponse.address( user.getAddress() );
        userResponse.createdAt( user.getCreatedAt() );

        userResponse.role( user.getRole().name() );

        return userResponse.build();
    }
}
