package com.eduhi.bookstore.dto;

import com.eduhi.bookstore.models.ReviewEntity;

import java.util.UUID;

public record ReviewInfo(
        UUID id,
        String comment
) {
    public static ReviewInfo from(ReviewEntity review) {
        return review == null
                ? null
                : new ReviewInfo(review.getId(), review.getComment());
    }
}
