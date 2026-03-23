package com.example.library.controller;

import com.example.library.service.BookService;
import com.example.library.service.IssueService;
import com.example.library.service.UserService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/issues")
@PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
@RequiredArgsConstructor
public class IssueController {

    private final IssueService issueService;
    private final BookService bookService;
    private final UserService userService;

    @GetMapping
    public String listIssues(Model model) {
        populatePage(model);
        return "issues/list";
    }

    @PostMapping("/issue")
    public String issueBook(
            @RequestParam Long bookId,
            @RequestParam Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
            RedirectAttributes redirectAttributes
    ) {
        try {
            issueService.issueBook(bookId, userId, dueDate);
            redirectAttributes.addFlashAttribute("successMessage", "Book issued successfully.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/issues";
    }

    @GetMapping("/return/{id}")
    public String returnBook(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            issueService.returnBook(id);
            redirectAttributes.addFlashAttribute("successMessage", "Book returned successfully.");
        } catch (RuntimeException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/issues";
    }

    private void populatePage(Model model) {
        model.addAttribute("activeIssues", issueService.getActiveIssues());
        model.addAttribute("issues", issueService.getAllIssues());
        model.addAttribute("books", bookService.getBooks(null).stream()
                .filter(book -> book.getAvailableCopies() != null && book.getAvailableCopies() > 0)
                .toList());
        model.addAttribute("members", userService.getMembers());
        model.addAttribute("defaultDueDate", LocalDate.now().plusWeeks(2));
    }
}
