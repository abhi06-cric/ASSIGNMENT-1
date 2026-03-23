package com.example.library.repository;

import com.example.library.entity.IssueRecord;
import com.example.library.entity.IssueStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IssueRecordRepository extends JpaRepository<IssueRecord, Long> {

    List<IssueRecord> findAllByOrderByIssueDateDesc();

    List<IssueRecord> findByStatusOrderByIssueDateDesc(IssueStatus status);

    List<IssueRecord> findByUserUsernameOrderByIssueDateDesc(String username);

    long countByStatus(IssueStatus status);

    long countByBookIdAndStatus(Long bookId, IssueStatus status);

    boolean existsByBookIdAndStatus(Long bookId, IssueStatus status);

    boolean existsByBookIdAndUserIdAndStatus(Long bookId, Long userId, IssueStatus status);
}
