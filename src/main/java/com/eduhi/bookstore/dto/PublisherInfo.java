package com.eduhi.bookstore.dto;

import com.eduhi.bookstore.models.PublisherEntity;

import java.util.UUID;

public record PublisherInfo(
        UUID id,
        String name
) {
    public static PublisherInfo from(PublisherEntity publisher) {
        return publisher == null
                ? null
                : new PublisherInfo(publisher.getId(), publisher.getName());
    }
}
