package com.group1.capstone.model.mapper;

import com.group1.capstone.model.dto.UserRequestDto;
import com.group1.capstone.model.entity.User;
import org.springframework.stereotype.Component;

import static org.springframework.beans.BeanUtils.copyProperties;

@Component
public class UserRequestMapper {

    public UserRequestDto toDto(User user) {
        UserRequestDto dto = new UserRequestDto();
        copyProperties(user, dto);
        return dto;
    }

    public User toEntity(UserRequestDto dto) {
        User user = new User();
        copyProperties(dto, user);
        return user;
    }
}
