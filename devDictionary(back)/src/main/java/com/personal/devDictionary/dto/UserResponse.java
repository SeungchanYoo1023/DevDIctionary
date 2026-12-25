package com.personal.devDictionary.dto;

import com.personal.devDictionary.entity.User;

public record UserResponse(
        Long id,
        String name,
        String email
) {

    public static UserResponse from(User user){
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
}
