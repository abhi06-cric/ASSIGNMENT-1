package com.example.library.service.impl;

import com.example.library.entity.Author;
import com.example.library.entity.Book;
import com.example.library.entity.IssueStatus;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.IssueRecordRepository;
import com.example.library.service.BookService;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final IssueRecordRepository issueRecordRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Book> getBooks(String keyword) {
        if (StringUtils.hasText(keyword)) {
            return bookRepository.findByTitleContainingIgnoreCaseOrIsbnContainingIgnoreCaseOrderByTitleAsc(
                    keyword.trim(), keyword.trim());
        }
        return bookRepository.findAll().stream()
                .sorted(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Book not found."));
    }

    @Override
    public Book saveBook(Book book) {
        if (book.getAuthor() == null || book.getAuthor().getId() == null) {
            throw new IllegalArgumentException("Please select an author.");
        }

        Author author = authorRepository.findById(book.getAuthor().getId())
                .orElseThrow(() -> new IllegalArgumentException("Author not found."));

        long issuedCopies = book.getId() == null
                ? 0
                : issueRecordRepository.countByBookIdAndStatus(book.getId(), IssueStatus.ISSUED);

        if (book.getTotalCopies() < issuedCopies) {
            throw new IllegalStateException("Total copies cannot be less than active issued copies.");
        }

        book.setAuthor(author);
        book.setAvailableCopies((int) (book.getTotalCopies() - issuedCopies));
        return bookRepository.save(book);
    }

    @Override
    public void deleteBook(Long id) {
        if (issueRecordRepository.existsByBookIdAndStatus(id, IssueStatus.ISSUED)) {
            throw new IllegalStateException("Return all active copies before deleting this book.");
        }
        bookRepository.delete(getBookById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public long countBooks() {
        return bookRepository.count();
    }
}
