package com.usta.chilecomparte.models.daos;

import com.usta.chilecomparte.entities.Testimony;
import com.usta.chilecomparte.entities.Testimony.Status;
import com.usta.chilecomparte.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestimonyDao extends JpaRepository<Testimony, Long> {

    List<Testimony> findByActiveTrueOrderByCreatedAtDesc();
    List<Testimony> findAllByOrderByCreatedAtDesc();
    List<Testimony> findByStatusOrderByCreatedAtDesc(Status status);
    List<Testimony> findByAuthorOrderByCreatedAtDesc(User author);
    long countByStatus(Status status);

    @Query(value = "SELECT * FROM testimonies WHERE active = true ORDER BY RANDOM() LIMIT :limit",
            nativeQuery = true)
    List<Testimony> findRandomActive(@Param("limit") int limit);
}