package com.example.demo.library.web;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.library.dto.BookRequest;
import com.example.demo.library.model.Author;
import com.example.demo.library.model.Book;
import com.example.demo.library.repo.AuthorRepository;
import com.example.demo.library.repo.BookRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookRepository books;
    private final AuthorRepository authors;

    public BookController(BookRepository books, AuthorRepository authors) {
        this.books = books;
        this.authors = authors;
    }

    @GetMapping
    public Page<Book> list(Pageable pageable) {
        return books.findAll(pageable);
    }

    @GetMapping("/{id}")
    public Book get(@PathVariable Long id) {
        return books.findById(id)
                .orElseThrow(() -> new NotFoundException("Book " + id + " not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book create(@Valid @RequestBody BookRequest req) {
        if (books.existsByIsbn(req.getIsbn())) {
            throw new IllegalArgumentException("ISBN already exists");
        }
        Author author = authors.findById(req.getAuthorId())
                .orElseThrow(() -> new NotFoundException("Author " + req.getAuthorId() + " not found"));

        Book b = new Book(req.getTitle(), req.getIsbn(), req.getPublishedYear(), author);
        return books.save(b);
    }

    @PutMapping("/{id}")
    public Book update(@PathVariable Long id, @Valid @RequestBody BookRequest req) {
        Book b = books.findById(id)
                .orElseThrow(() -> new NotFoundException("Book " + id + " not found"));

        Author author = authors.findById(req.getAuthorId())
                .orElseThrow(() -> new NotFoundException("Author " + req.getAuthorId() + " not found"));

        if (!b.getIsbn().equals(req.getIsbn()) && books.existsByIsbn(req.getIsbn())) {
            throw new IllegalArgumentException("ISBN already exists");
        }

        b.setTitle(req.getTitle());
        b.setIsbn(req.getIsbn());
        b.setPublishedYear(req.getPublishedYear());
        b.setAuthor(author);
        return books.save(b);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!books.existsById(id)) {
            throw new NotFoundException("Book " + id + " not found");
        }
        books.deleteById(id);
    }
}
