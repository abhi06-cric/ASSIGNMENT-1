package com.example.library.service.impl;

import com.example.library.entity.Author;
import com.example.library.repository.AuthorRepository;
import com.example.library.service.AuthorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthorServiceImpl implements AuthorService {

    private final AuthorRepository authorRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Author> getAuthors(String keyword) {
        if (StringUtils.hasText(keyword)) {
            return authorRepository.findByNameContainingIgnoreCaseOrderByNameAsc(keyword.trim());
        }
        return authorRepository.findAll().stream().sorted((left, right) -> left.getName().compareToIgnoreCase(right.getName())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Author getAuthorById(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Author not found."));
    }

    @Override
    public Author saveAuthor(Author author) {
        return authorRepository.save(author);
    }

    @Override
    public void deleteAuthor(Long id) {
        Author author = getAuthorById(id);
        if (!author.getBooks().isEmpty()) {
            throw new IllegalStateException("Delete books linked to this author before removing the author.");
        }
        authorRepository.delete(author);
    }

    @Override
    @Transactional(readOnly = true)
    public long countAuthors() {
        return authorRepository.count();
    }
}
