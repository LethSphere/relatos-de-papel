package com.relatos.catalogue.mapper;

import com.relatos.catalogue.dto.BookRequest;
import com.relatos.catalogue.dto.BookResponse;
import com.relatos.catalogue.entity.Book;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {
    public Book toEntity(BookRequest request) {
        Book book = new Book();
        apply(book, request);
        return book;
    }

    public void apply(Book book, BookRequest request) {
        book.setTitle(request.getTitle().trim());
        book.setAuthor(request.getAuthor().trim());
        book.setPublicationDate(request.getPublicationDate());
        book.setCategory(request.getCategory().trim());
        book.setIsbn(request.getIsbn().trim());
        book.setRating(request.getRating());
        book.setVisible(request.getVisible());
        book.setStock(request.getStock());
        book.setPrice(request.getPrice());
        book.setDescription(request.getDescription().trim());
        book.setImageUrl(request.getImageUrl().trim());
    }

    public BookResponse toResponse(Book book) {
        BookResponse response = new BookResponse();
        response.setId(book.getId());
        response.setTitle(book.getTitle());
        response.setAuthor(book.getAuthor());
        response.setPublicationDate(book.getPublicationDate());
        response.setCategory(book.getCategory());
        response.setIsbn(book.getIsbn());
        response.setRating(book.getRating());
        response.setVisible(book.getVisible());
        response.setStock(book.getStock());
        response.setPrice(book.getPrice());
        response.setDescription(book.getDescription());
        response.setImageUrl(book.getImageUrl());
        response.setCreatedAt(book.getCreatedAt());
        response.setUpdatedAt(book.getUpdatedAt());
        return response;
    }
}
