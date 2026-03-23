package com.example.library.service;

import com.example.library.entity.IssueRecord;
import java.time.LocalDate;
import java.util.List;

public interface IssueService {

    List<IssueRecord> getAllIssues();

    List<IssueRecord> getActiveIssues();

    List<IssueRecord> getIssuesForUser(String username);

    IssueRecord issueBook(Long bookId, Long userId, LocalDate dueDate);

    void returnBook(Long issueRecordId);

    long countActiveIssues();
}
