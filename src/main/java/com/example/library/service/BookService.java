package com.example.library.service;

import com.example.library.entity.Book;
import java.util.List;

public interface BookService {

    List<Book> getBooks(String keyword);

    Book getBookById(Long id);

    Book saveBook(Book book);

    void deleteBook(Long id);

    long countBooks();
}
