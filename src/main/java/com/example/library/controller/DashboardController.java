package com.example.library.controller;

import com.example.library.entity.User;
import com.example.library.service.AuthorService;
import com.example.library.service.BookService;
import com.example.library.service.IssueService;
import com.example.library.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final BookService bookService;
    private final AuthorService authorService;
    private final IssueService issueService;
    private final UserService userService;

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User currentUser = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        model.addAttribute("currentUser", currentUser);

        if (currentUser.hasRole("ROLE_MEMBER")) {
            model.addAttribute("myIssues", issueService.getIssuesForUser(currentUser.getUsername()));
        } else {
            model.addAttribute("bookCount", bookService.countBooks());
            model.addAttribute("authorCount", authorService.countAuthors());
            model.addAttribute("memberCount", userService.getMembers().size());
            model.addAttribute("activeIssueCount", issueService.countActiveIssues());
            model.addAttribute("activeIssues", issueService.getActiveIssues());
        }

        return "dashboard";
    }
}
