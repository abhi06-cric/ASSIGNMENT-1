package com.example.library.service;

import com.example.library.entity.Author;
import java.util.List;

public interface AuthorService {

    List<Author> getAuthors(String keyword);

    Author getAuthorById(Long id);

    Author saveAuthor(Author author);

    void deleteAuthor(Long id);

    long countAuthors();
}
