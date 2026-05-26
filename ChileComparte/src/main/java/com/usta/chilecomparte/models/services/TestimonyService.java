package com.usta.chilecomparte.models.services;

import com.usta.chilecomparte.entities.Testimony;
import com.usta.chilecomparte.entities.Testimony.Status;
import com.usta.chilecomparte.entities.User;

import java.util.List;
import java.util.Optional;

public interface TestimonyService {

    Testimony save(Testimony testimony);
    Testimony update(Long id, Testimony newData);
    Optional<Testimony> findById(Long id);
    List<Testimony> findAllActive();
    List<Testimony> findAll();
    List<Testimony> findByStatus(Status status);
    List<Testimony> findByAuthor(User author);
    List<Testimony> findRandomActive(int limit);  // ← nuevo

    void approve(Long id);
    void reject(Long id);
    void activate(Long id);
    void deactivate(Long id);
    void delete(Long id);

    long countByStatus(Status status);
}