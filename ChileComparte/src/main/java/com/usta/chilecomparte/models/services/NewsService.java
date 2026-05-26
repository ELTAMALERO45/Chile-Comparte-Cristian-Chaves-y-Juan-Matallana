package com.usta.chilecomparte.models.services;

import com.usta.chilecomparte.entities.News;
import com.usta.chilecomparte.entities.News.Status;
import com.usta.chilecomparte.entities.User;

import java.util.List;
import java.util.Optional;

public interface NewsService {

    // CRUD
    News save(News news);
    News update(Long id, News newData);
    Optional<News> findById(Long id);
    List<News> findAll();
    List<News> findAllPublished();
    List<News> findLatestPublished(int limit);
    List<News> findRandomPublished(int limit);
    List<News> findByAuthor(User author);

    // Filtrar por estado
    List<News> findByStatus(Status status);

    // Estados - Admin modera
    void approve(Long id);   // PENDING → PUBLISHED
    void reject(Long id);    // PENDING → REJECTED

    // Estados anteriores (compatibilidad)
    void publish(Long id);
    void revertToDraft(Long id);
    void delete(Long id);

    long countByStatus(Status status);
}