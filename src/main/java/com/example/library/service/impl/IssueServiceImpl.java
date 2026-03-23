package com.example.library.service.impl;

import com.example.library.entity.Book;
import com.example.library.entity.IssueRecord;
import com.example.library.entity.IssueStatus;
import com.example.library.entity.User;
import com.example.library.repository.BookRepository;
import com.example.library.repository.IssueRecordRepository;
import com.example.library.repository.UserRepository;
import com.example.library.service.IssueService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class IssueServiceImpl implements IssueService {

    private final IssueRecordRepository issueRecordRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<IssueRecord> getAllIssues() {
        return issueRecordRepository.findAllByOrderByIssueDateDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<IssueRecord> getActiveIssues() {
        return issueRecordRepository.findByStatusOrderByIssueDateDesc(IssueStatus.ISSUED);
    }

    @Override
    @Transactional(readOnly = true)
    public List<IssueRecord> getIssuesForUser(String username) {
        return issueRecordRepository.findByUserUsernameOrderByIssueDateDesc(username);
    }

    @Override
    public IssueRecord issueBook(Long bookId, Long userId, LocalDate dueDate) {
        if (dueDate == null || dueDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Due date must be today or later.");
        }

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found."));

        if (!user.hasRole("ROLE_MEMBER")) {
            throw new IllegalStateException("Books can only be issued to member accounts.");
        }

        if (book.getAvailableCopies() == null || book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No copies are available for this book.");
        }

        if (issueRecordRepository.existsByBookIdAndUserIdAndStatus(bookId, userId, IssueStatus.ISSUED)) {
            throw new IllegalStateException("This member already has an active issue for the selected book.");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        IssueRecord issueRecord = IssueRecord.builder()
                .book(book)
                .user(user)
                .issueDate(LocalDate.now())
                .dueDate(dueDate)
                .status(IssueStatus.ISSUED)
                .build();

        return issueRecordRepository.save(issueRecord);
    }

    @Override
    public void returnBook(Long issueRecordId) {
        IssueRecord issueRecord = issueRecordRepository.findById(issueRecordId)
                .orElseThrow(() -> new IllegalArgumentException("Issue record not found."));

        if (issueRecord.getStatus() == IssueStatus.RETURNED) {
            throw new IllegalStateException("This issue record is already closed.");
        }

        Book book = issueRecord.getBook();
        book.setAvailableCopies(Math.min(book.getTotalCopies(), book.getAvailableCopies() + 1));
        bookRepository.save(book);

        issueRecord.setStatus(IssueStatus.RETURNED);
        issueRecord.setReturnDate(LocalDate.now());
        issueRecordRepository.save(issueRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveIssues() {
        return issueRecordRepository.countByStatus(IssueStatus.ISSUED);
    }
}
