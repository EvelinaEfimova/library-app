package com.example.demo.library.web;

import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.demo.library.model.Author;
import com.example.demo.library.model.Book;
import com.example.demo.library.repo.AuthorRepository;
import com.example.demo.library.repo.BookRepository;

@SpringBootTest
@AutoConfigureMockMvc
class BookApiPageableTest {

    @Autowired MockMvc mvc;
    @Autowired BookRepository books;
    @Autowired AuthorRepository authors;

    @SuppressWarnings("unused")
    @BeforeEach
    void setUp() {
        books.deleteAll();
        authors.deleteAll();

        Author a = authors.save(new Author("Test Author", "test@example.com"));

        IntStream.rangeClosed(1, 10).forEach(i -> {
            books.save(new Book("Book " + i, "ISBN-" + i, 2000 + i, a));
        });
    }

    @Test
    void listBooks_shouldReturnPagedResult() throws Exception {
        mvc.perform(get("/api/books?page=0&size=5&sort=title,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.totalElements").value(10))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.number").value(0));
    }
}
