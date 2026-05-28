package com.relatos.catalogue.repository;

import com.relatos.catalogue.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {
    boolean existsByIsbnAndIdNot(String isbn, Long id);

    boolean existsByIsbn(String isbn);
}
