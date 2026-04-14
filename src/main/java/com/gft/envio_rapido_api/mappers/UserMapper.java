package com.gft.envio_rapido_api.mappers;

import com.gft.envio_rapido_api.dto.requests.UserRequestDto;
import com.gft.envio_rapido_api.dto.response.UserResponseDto;
import com.gft.envio_rapido_api.models.User;
import com.gft.envio_rapido_api.utils.Role;

import java.util.Set;

public class UserMapper {
    public static UserResponseDto toDto (User user) {
        return UserResponseDto.builder()
                .id(user.getId().toString())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().toString())
                .phone(user.getPhone())
                .build();
    }

    public static User toEntity (UserRequestDto userRequestDto) {
        return User.builder()
                .name(userRequestDto.name())
                .email(userRequestDto.email())
                .phone(userRequestDto.phone())
                .role(Set.of(Role.ROLE_USER))
                .build();
    }
}
