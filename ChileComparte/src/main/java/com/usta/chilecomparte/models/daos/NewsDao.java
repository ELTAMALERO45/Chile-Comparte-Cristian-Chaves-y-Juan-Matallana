package com.usta.chilecomparte.models.daos;

import com.usta.chilecomparte.entities.News;
import com.usta.chilecomparte.entities.News.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NewsDao extends JpaRepository<News, Long> {

    List<News> findByStatusOrderByPublishedAtDesc(Status status);

    List<News> findByStatusOrderByCreatedAtDesc(Status status);

    List<News> findAllByOrderByCreatedAtDesc();

    long countByStatus(Status status);

    @Query(value = "SELECT * FROM news WHERE status = 'PUBLISHED' ORDER BY RANDOM() LIMIT :limit",
            nativeQuery = true)
    List<News> findRandomPublished(@Param("limit") int limit);

    @Query(value = "SELECT * FROM news WHERE status = 'PUBLISHED' ORDER BY published_at DESC",
            nativeQuery = true)
    List<News> findLatestPublished(org.springframework.data.domain.Pageable pageable);
}