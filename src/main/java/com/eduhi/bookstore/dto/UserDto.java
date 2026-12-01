package com.eduhi.bookstore.dto;

import com.eduhi.bookstore.models.UserEntity;

import java.time.Instant;
import java.util.UUID;

public record UserDto(
        UUID userID,
        String name,
        String email,
        Instant created,
        Instant updated
) {
    public static UserDto from(UserEntity user) {
        return new UserDto(
                user.getUserID(),
                user.getName(),
                user.getEmail(),
                user.getCreated(),
                user.getUpdated()
        );
    }
}
