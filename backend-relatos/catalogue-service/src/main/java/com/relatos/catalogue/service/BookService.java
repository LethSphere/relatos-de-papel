package com.relatos.catalogue.service;

import com.relatos.catalogue.dto.BookAvailabilityResponse;
import com.relatos.catalogue.dto.BookPatchRequest;
import com.relatos.catalogue.dto.BookRequest;
import com.relatos.catalogue.dto.BookResponse;
import com.relatos.catalogue.dto.BookSearchRequest;
import com.relatos.catalogue.entity.Book;
import com.relatos.catalogue.exception.BadRequestException;
import com.relatos.catalogue.exception.ResourceNotFoundException;
import com.relatos.catalogue.mapper.BookMapper;
import com.relatos.catalogue.repository.BookRepository;
import com.relatos.catalogue.specification.BookSpecifications;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class BookService {
    private final BookRepository repository;
    private final BookMapper mapper;
    private final Validator validator;

    public BookService(BookRepository repository, BookMapper mapper, Validator validator) {
        this.repository = repository;
        this.mapper = mapper;
        this.validator = validator;
    }

    public List<BookResponse> findAllVisible() {
        return repository.findAll(BookSpecifications.visibleEquals(true))
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    public BookResponse findById(Long id) {
        return mapper.toResponse(getBook(id));
    }

    public List<BookResponse> search(BookSearchRequest request) {
        Specification<Book> specification = BookSpecifications.withFilters(request);
        if (request.getVisible() == null) {
            specification = specification.and(BookSpecifications.visibleEquals(true));
        }

        return repository.findAll(specification)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        validateIsbn(null, request.getIsbn());
        Book saved = repository.save(mapper.toEntity(request));
        return mapper.toResponse(saved);
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        Book book = getBook(id);
        validateIsbn(id, request.getIsbn());
        mapper.apply(book, request);
        return mapper.toResponse(repository.save(book));
    }

    @Transactional
    public BookResponse patch(Long id, BookPatchRequest request) {
        Book book = getBook(id);

        if (request.getTitle() != null) {
            book.setTitle(request.getTitle().trim());
        }
        if (request.getAuthor() != null) {
            book.setAuthor(request.getAuthor().trim());
        }
        if (request.getPublicationDate() != null) {
            book.setPublicationDate(request.getPublicationDate());
        }
        if (request.getCategory() != null) {
            book.setCategory(request.getCategory().trim());
        }
        if (request.getIsbn() != null) {
            validateIsbn(id, request.getIsbn());
            book.setIsbn(request.getIsbn().trim());
        }
        if (request.getRating() != null) {
            book.setRating(request.getRating());
        }
        if (request.getVisible() != null) {
            book.setVisible(request.getVisible());
        }
        if (request.getStock() != null) {
            book.setStock(request.getStock());
        }
        if (request.getPrice() != null) {
            book.setPrice(request.getPrice());
        }
        if (request.getDescription() != null) {
            book.setDescription(request.getDescription().trim());
        }
        if (request.getImageUrl() != null) {
            book.setImageUrl(request.getImageUrl().trim());
        }

        validatePatchedBook(book);
        return mapper.toResponse(repository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        Book book = getBook(id);
        repository.delete(book);
    }

    public BookAvailabilityResponse checkAvailability(Long id, int quantity) {
        if (quantity <= 0) {
            throw new BadRequestException("La cantidad debe ser mayor que cero");
        }

        Book book = repository.findById(id).orElse(null);
        BookAvailabilityResponse response = new BookAvailabilityResponse();
        response.setId(id);

        if (book == null) {
            response.setExists(false);
            response.setVisible(false);
            response.setEnoughStock(false);
            response.setPriceValid(false);
            response.setAvailableStock(0);
            response.setMessage("El libro no existe");
            return response;
        }

        response.setId(book.getId());
        response.setTitle(book.getTitle());
        response.setExists(true);
        response.setVisible(Boolean.TRUE.equals(book.getVisible()));
        response.setEnoughStock(book.getStock() != null && book.getStock() >= quantity);
        response.setPriceValid(book.getPrice() != null && book.getPrice().compareTo(BigDecimal.ZERO) >= 0);
        response.setAvailableStock(book.getStock());
        response.setPrice(book.getPrice());

        if (!response.isVisible()) {
            response.setMessage("El libro está oculto");
        } else if (!response.isEnoughStock()) {
            response.setMessage("El libro no tiene stock suficiente");
        } else if (!response.isPriceValid()) {
            response.setMessage("El libro no tiene un precio válido");
        } else {
            response.setMessage("Disponible");
        }

        return response;
    }

    private Book getBook(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el libro con id " + id));
    }

    private void validateIsbn(Long currentId, String isbn) {
        String normalizedIsbn = isbn == null ? null : isbn.trim();
        boolean exists = currentId == null
                ? repository.existsByIsbn(normalizedIsbn)
                : repository.existsByIsbnAndIdNot(normalizedIsbn, currentId);

        if (exists) {
            throw new BadRequestException("Ya existe un libro con el ISBN " + normalizedIsbn);
        }
    }

    private void validatePatchedBook(Book book) {
        Set<ConstraintViolation<BookPatchCandidate>> violations = validator.validate(BookPatchCandidate.from(book));
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .findFirst()
                    .orElse("Los datos del libro no son válidos");
            throw new BadRequestException(message);
        }
    }

    private record BookPatchCandidate(
            @jakarta.validation.constraints.NotBlank String title,
            @jakarta.validation.constraints.NotBlank String author,
            @jakarta.validation.constraints.NotNull java.time.LocalDate publicationDate,
            @jakarta.validation.constraints.NotBlank String category,
            @jakarta.validation.constraints.NotBlank String isbn,
            @jakarta.validation.constraints.NotNull @jakarta.validation.constraints.DecimalMin("1.0") @jakarta.validation.constraints.DecimalMax("5.0") BigDecimal rating,
            @jakarta.validation.constraints.NotNull Boolean visible,
            @jakarta.validation.constraints.NotNull @jakarta.validation.constraints.Min(0) Integer stock,
            @jakarta.validation.constraints.NotNull @jakarta.validation.constraints.DecimalMin("0.0") BigDecimal price,
            @jakarta.validation.constraints.NotBlank String description,
            @jakarta.validation.constraints.NotBlank String imageUrl
    ) {
        private static BookPatchCandidate from(Book book) {
            return new BookPatchCandidate(
                    book.getTitle(),
                    book.getAuthor(),
                    book.getPublicationDate(),
                    book.getCategory(),
                    book.getIsbn(),
                    book.getRating(),
                    book.getVisible(),
                    book.getStock(),
                    book.getPrice(),
                    book.getDescription(),
                    book.getImageUrl()
            );
        }
    }
}
