package com.relatos.catalogue.specification;

import com.relatos.catalogue.dto.BookSearchRequest;
import com.relatos.catalogue.entity.Book;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public final class BookSpecifications {
    private BookSpecifications() {
    }

    public static Specification<Book> withFilters(BookSearchRequest request) {
        return Specification.where(titleContains(request.getTitle()))
                .and(authorContains(request.getAuthor()))
                .and(isbnContains(request.getIsbn()))
                .and(categoryContains(request.getCategory()))
                .and(publicationDateEquals(request.getPublicationDate()))
                .and(ratingEquals(request.getRating()))
                .and(ratingBetween(request.getRatingMin(), request.getRatingMax()))
                .and(visibleEquals(request.getVisible()));
    }

    private static Specification<Book> titleContains(String title) {
        return (root, query, builder) -> hasText(title)
                ? builder.like(builder.lower(root.get("title")), "%" + title.trim().toLowerCase() + "%")
                : null;
    }

    private static Specification<Book> authorContains(String author) {
        return (root, query, builder) -> hasText(author)
                ? builder.like(builder.lower(root.get("author")), "%" + author.trim().toLowerCase() + "%")
                : null;
    }

    private static Specification<Book> isbnContains(String isbn) {
        return (root, query, builder) -> hasText(isbn)
                ? builder.like(builder.lower(root.get("isbn")), "%" + isbn.trim().toLowerCase() + "%")
                : null;
    }

    private static Specification<Book> categoryContains(String category) {
        return (root, query, builder) -> hasText(category)
                ? builder.like(builder.lower(root.get("category")), "%" + category.trim().toLowerCase() + "%")
                : null;
    }

    private static Specification<Book> publicationDateEquals(java.time.LocalDate publicationDate) {
        return (root, query, builder) -> publicationDate == null ? null : builder.equal(root.get("publicationDate"), publicationDate);
    }

    private static Specification<Book> ratingEquals(BigDecimal rating) {
        return (root, query, builder) -> rating == null ? null : builder.equal(root.get("rating"), rating);
    }

    private static Specification<Book> ratingBetween(BigDecimal min, BigDecimal max) {
        return (root, query, builder) -> {
            if (min == null && max == null) {
                return null;
            }
            if (min == null) {
                return builder.lessThanOrEqualTo(root.get("rating"), max);
            }
            if (max == null) {
                return builder.greaterThanOrEqualTo(root.get("rating"), min);
            }
            return builder.between(root.get("rating"), min, max);
        };
    }

    public static Specification<Book> visibleEquals(Boolean visible) {
        return (root, query, builder) -> visible == null ? null : builder.equal(root.get("visible"), visible);
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
