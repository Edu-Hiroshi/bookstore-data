package com.eduhi.bookstore.dto;

import com.eduhi.bookstore.models.PublisherEntity;

import java.util.UUID;

public record PublisherDto(
        UUID id,
        String name
) {
    public static PublisherDto from(PublisherEntity publisher) {
        return new PublisherDto(
                publisher.getId(),
                publisher.getName()
        );
    }
}
