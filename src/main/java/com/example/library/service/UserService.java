package com.example.library.service;

import com.example.library.entity.User;
import java.util.List;
import java.util.Optional;

public interface UserService {

    Optional<User> findByUsername(String username);

    List<User> getMembers();

    long countUsers();
}
