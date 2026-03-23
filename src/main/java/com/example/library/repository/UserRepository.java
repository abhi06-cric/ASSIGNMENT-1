package com.example.library.repository;

import com.example.library.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    List<User> findDistinctByRoles_NameOrderByFullNameAsc(String roleName);
}
