package com.example.library.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Book title is required.")
    @Column(nullable = false)
    private String title;

    @NotBlank(message = "ISBN is required.")
    @Column(nullable = false, unique = true, length = 32)
    private String isbn;

    @NotBlank(message = "Genre is required.")
    @Column(nullable = false)
    private String genre;

    @NotNull(message = "Total copies are required.")
    @Min(value = 1, message = "At least one copy is required.")
    @Column(nullable = false)
    private Integer totalCopies;

    @Builder.Default
    @Column(nullable = false)
    private Integer availableCopies = 0;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    @NotNull(message = "Please select an author.")
    private Author author;

    @PrePersist
    public void initializeAvailableCopies() {
        if (availableCopies == null && totalCopies != null) {
            availableCopies = totalCopies;
        }
    }
}
