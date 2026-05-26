package com.usta.chilecomparte.models.services;

import com.usta.chilecomparte.entities.User;
import com.usta.chilecomparte.models.daos.NewsDao;
import com.usta.chilecomparte.entities.News;
import com.usta.chilecomparte.entities.News.Status;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class NewsServiceImpl implements NewsService {

    @Autowired
    private NewsDao newsDao;

    // ───────── CRUD ─────────

    @Override
    public News save(News news) {
        // Toda noticia creada por un usuario queda PENDIENTE por defecto
        news.setStatus(Status.PENDING);
        return newsDao.save(news);
    }

    @Override
    public News update(Long id, News newData) {
        News existing = newsDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Noticia no encontrada con ID: " + id));

        existing.setTitle(newData.getTitle());
        existing.setSummary(newData.getSummary());
        existing.setContent(newData.getContent());
        existing.setImageUrl(newData.getImageUrl());
        // No se permite cambiar el estado desde el formulario de usuario

        return newsDao.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<News> findById(Long id) {
        return newsDao.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<News> findAll() {
        return newsDao.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<News> findAllPublished() {
        return newsDao.findByStatusOrderByPublishedAtDesc(Status.PUBLISHED);
    }

    @Override
    @Transactional(readOnly = true)
    public List<News> findByStatus(Status status) {
        return newsDao.findByStatusOrderByCreatedAtDesc(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<News> findLatestPublished(int limit) {
        return newsDao.findLatestPublished(Pageable.ofSize(limit));
    }

    @Override
    @Transactional(readOnly = true)
    public List<News> findRandomPublished(int limit) {
        return newsDao.findRandomPublished(limit);
    }

    @Override
    public List<News> findByAuthor(User author) {
        return List.of();
    }

    // ───────── MODERACIÓN (solo Admin) ─────────

    @Override
    public void approve(Long id) {
        News news = newsDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Noticia no encontrada con ID: " + id));

        news.setStatus(Status.PUBLISHED);
        news.setPublishedAt(LocalDateTime.now());
        newsDao.save(news);
    }

    @Override
    public void reject(Long id) {
        News news = newsDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Noticia no encontrada con ID: " + id));

        news.setStatus(Status.REJECTED);
        newsDao.save(news);
    }

    // ───────── ESTADOS (compatibilidad) ─────────

    @Override
    public void publish(Long id) {
        approve(id);
    }

    @Override
    public void revertToDraft(Long id) {
        News news = newsDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Noticia no encontrada con ID: " + id));

        news.setStatus(Status.PENDING);
        newsDao.save(news);
    }

    // ───────── DELETE ─────────

    @Override
    public void delete(Long id) {
        if (!newsDao.existsById(id)) {
            throw new IllegalArgumentException("Noticia no encontrada con ID: " + id);
        }
        newsDao.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(Status status) {
        return newsDao.countByStatus(status);
    }
}