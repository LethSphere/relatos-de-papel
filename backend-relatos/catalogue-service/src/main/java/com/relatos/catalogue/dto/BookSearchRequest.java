package com.relatos.catalogue.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public class BookSearchRequest {
    private String title;
    private String author;
    private String isbn;
    private String category;
    private LocalDate publicationDate;
    private BigDecimal rating;
    private BigDecimal ratingMin;
    private BigDecimal ratingMax;
    private Boolean visible;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    public LocalDate getPublicationDate() {
        return publicationDate;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public void setPublicationDate(LocalDate publicationDate) {
        this.publicationDate = publicationDate;
    }

    public BigDecimal getRatingMin() {
        return ratingMin;
    }

    public void setRatingMin(BigDecimal ratingMin) {
        this.ratingMin = ratingMin;
    }

    public BigDecimal getRatingMax() {
        return ratingMax;
    }

    public void setRatingMax(BigDecimal ratingMax) {
        this.ratingMax = ratingMax;
    }

    public Boolean getVisible() {
        return visible;
    }

    public void setVisible(Boolean visible) {
        this.visible = visible;
    }
}
