package com.example.demo.library.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.library.model.Author;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    boolean existsByEmail(String email);
}
