package com.eduhi.bookstore.dto;

import com.eduhi.bookstore.models.BookEntity;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record BookDto(
        UUID id,
        String title,
        PublisherInfo publisher,
        Set<AuthorDto> authors,
        ReviewInfo review,
        Instant created,
        Instant updated
) {
    public static BookDto from(BookEntity book) {
        return new BookDto(
                book.getId(),
                book.getTitle(),
                PublisherInfo.from(book.getPublisher()),
                book.getAuthors()
                    .stream()
                    .map(AuthorDto::from)
                    .collect(java.util.stream.Collectors.toUnmodifiableSet()),
                ReviewInfo.from(book.getReview()),
                book.getCreated(),
                book.getUpdated()
        );
    }
}
