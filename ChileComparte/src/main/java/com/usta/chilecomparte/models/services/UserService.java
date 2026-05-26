package com.usta.chilecomparte.services;

import com.usta.chilecomparte.entities.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User save(User user);
    User register(User user, String roleName);
    Optional<User> findById(Long id);
    Optional<User> findByEmail(String email);
    List<User> findAll();
    List<User> findAllActive();
    boolean changePassword(Long id, String currentPassword, String newPassword);
    void activate(Long id);
    void deactivate(Long id);
    void delete(Long id);
    boolean existsByEmail(String email);
}