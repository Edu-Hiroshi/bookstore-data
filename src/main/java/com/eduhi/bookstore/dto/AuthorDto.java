package com.eduhi.bookstore.dto;

import com.eduhi.bookstore.models.AuthorEntity;

import java.util.UUID;

public record AuthorDto(
        UUID id,
        String name
) {
    public static AuthorDto from(AuthorEntity author) {
        return new AuthorDto(
                author.getId(),
                author.getName()
        );
    }
}
