package com.example.library.config;

import com.example.library.entity.Author;
import com.example.library.entity.Book;
import com.example.library.entity.Role;
import com.example.library.entity.User;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.RoleRepository;
import com.example.library.repository.UserRepository;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner seedData() {
        return args -> {
            Role adminRole = getOrCreateRole("ROLE_ADMIN");
            Role librarianRole = getOrCreateRole("ROLE_LIBRARIAN");
            Role memberRole = getOrCreateRole("ROLE_MEMBER");

            if (userRepository.count() == 0) {
                userRepository.saveAll(List.of(
                        User.builder()
                                .fullName("Admin User")
                                .username("admin")
                                .password(passwordEncoder.encode("admin123"))
                                .roles(Set.of(adminRole))
                                .enabled(true)
                                .build(),
                        User.builder()
                                .fullName("Library Staff")
                                .username("librarian")
                                .password(passwordEncoder.encode("lib123"))
                                .roles(Set.of(librarianRole))
                                .enabled(true)
                                .build(),
                        User.builder()
                                .fullName("John Reader")
                                .username("member")
                                .password(passwordEncoder.encode("member123"))
                                .roles(Set.of(memberRole))
                                .enabled(true)
                                .build(),
                        User.builder()
                                .fullName("Sara Student")
                                .username("student")
                                .password(passwordEncoder.encode("student123"))
                                .roles(Set.of(memberRole))
                                .enabled(true)
                                .build()
                ));
            }

            if (authorRepository.count() == 0 && bookRepository.count() == 0) {
                Author georgeOrwell = authorRepository.save(Author.builder()
                        .name("George Orwell")
                        .biography("English novelist and essayist known for political fiction and dystopian narratives.")
                        .build());

                Author janeAusten = authorRepository.save(Author.builder()
                        .name("Jane Austen")
                        .biography("English novelist whose work explores society, family, and class.")
                        .build());

                Author jamesClear = authorRepository.save(Author.builder()
                        .name("James Clear")
                        .biography("Author focused on habits, behavior change, and practical self-improvement.")
                        .build());

                bookRepository.saveAll(List.of(
                        Book.builder()
                                .title("1984")
                                .isbn("9780451524935")
                                .genre("Dystopian")
                                .totalCopies(5)
                                .availableCopies(5)
                                .author(georgeOrwell)
                                .build(),
                        Book.builder()
                                .title("Animal Farm")
                                .isbn("9780451526342")
                                .genre("Political Satire")
                                .totalCopies(4)
                                .availableCopies(4)
                                .author(georgeOrwell)
                                .build(),
                        Book.builder()
                                .title("Pride and Prejudice")
                                .isbn("9780141439518")
                                .genre("Classic Fiction")
                                .totalCopies(6)
                                .availableCopies(6)
                                .author(janeAusten)
                                .build(),
                        Book.builder()
                                .title("Atomic Habits")
                                .isbn("9780735211292")
                                .genre("Self Help")
                                .totalCopies(3)
                                .availableCopies(3)
                                .author(jamesClear)
                                .build()
                ));
            }
        };
    }

    private Role getOrCreateRole(String roleName) {
        return roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(Role.builder().name(roleName).build()));
    }
}
