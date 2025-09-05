package com.example.demo.library.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.library.model.Book;

public interface BookRepository extends JpaRepository<Book, Long> {
    boolean existsByIsbn(String isbn);
}
