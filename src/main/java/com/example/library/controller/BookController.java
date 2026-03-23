package com.example.library.controller;

import com.example.library.entity.Author;
import com.example.library.entity.Book;
import com.example.library.service.AuthorService;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final AuthorService authorService;

    @GetMapping
    public String listBooks(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("books", bookService.getBooks(keyword));
        model.addAttribute("keyword", keyword);
        return "books/list";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/new")
    public String newBook(Model model) {
        Book book = new Book();
        book.setAuthor(new Author());

        model.addAttribute("book", book);
        model.addAttribute("authors", authorService.getAuthors(null));
        model.addAttribute("formTitle", "Add Book");
        return "books/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/edit/{id}")
    public String editBook(@PathVariable Long id, Model model) {
        Book book = bookService.getBookById(id);
        if (book.getAuthor() == null) {
            book.setAuthor(new Author());
        }

        model.addAttribute("book", book);
        model.addAttribute("authors", authorService.getAuthors(null));
        model.addAttribute("formTitle", "Edit Book");
        return "books/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/save")
    public String saveBook(
            @Valid @ModelAttribute("book") Book book,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (book.getAuthor() == null) {
            book.setAuthor(new Author());
        }

        if (book.getAuthor().getId() == null) {
            bindingResult.rejectValue("author", "author.required", "Please select an author.");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("authors", authorService.getAuthors(null));
            model.addAttribute("formTitle", book.getId() == null ? "Add Book" : "Edit Book");
            return "books/form";
        }

        try {
            bookService.saveBook(book);
            redirectAttributes.addFlashAttribute("successMessage", "Book saved successfully.");
            return "redirect:/books";
        } catch (RuntimeException exception) {
            model.addAttribute("authors", authorService.getAuthors(null));
            model.addAttribute("formTitle", book.getId() == null ? "Add Book" : "Edit Book");
            model.addAttribute("errorMessage", exception.getMessage());
            return "books/form";
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookService.deleteBook(id);
            redirectAttributes.addFlashAttribute("successMessage", "Book deleted successfully.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/books";
    }
}
