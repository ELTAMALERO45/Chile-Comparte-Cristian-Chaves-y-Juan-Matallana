package com.usta.chilecomparte.models.services;

import com.usta.chilecomparte.models.daos.TestimonyDao;
import com.usta.chilecomparte.entities.Testimony;
import com.usta.chilecomparte.entities.Testimony.Status;
import com.usta.chilecomparte.entities.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TestimonyServiceImpl implements TestimonyService {

    private final TestimonyDao testimonyDao;

    public TestimonyServiceImpl(TestimonyDao testimonyDao) {
        this.testimonyDao = testimonyDao;
    }

    @Override
    public Testimony save(Testimony testimony) {
        testimony.setStatus(Status.PENDING);
        testimony.setActive(false);
        return testimonyDao.save(testimony);
    }

    @Override
    public Testimony update(Long id, Testimony newData) {
        Testimony existing = getOrThrow(id);
        existing.setName(newData.getName());
        existing.setJobTitle(newData.getJobTitle());
        existing.setText(newData.getText());
        existing.setPhotoUrl(newData.getPhotoUrl());
        existing.setInstagramUrl(newData.getInstagramUrl());
        existing.setFacebookUrl(newData.getFacebookUrl());
        return testimonyDao.save(existing);
    }

    @Override @Transactional(readOnly = true)
    public Optional<Testimony> findById(Long id) { return testimonyDao.findById(id); }

    @Override @Transactional(readOnly = true)
    public List<Testimony> findAllActive() {
        return testimonyDao.findByActiveTrueOrderByCreatedAtDesc();
    }

    @Override @Transactional(readOnly = true)
    public List<Testimony> findAll() {
        return testimonyDao.findAllByOrderByCreatedAtDesc();
    }

    @Override @Transactional(readOnly = true)
    public List<Testimony> findByStatus(Status status) {
        return testimonyDao.findByStatusOrderByCreatedAtDesc(status);
    }

    @Override @Transactional(readOnly = true)
    public List<Testimony> findByAuthor(User author) {
        return testimonyDao.findByAuthorOrderByCreatedAtDesc(author);
    }

    @Override @Transactional(readOnly = true)
    public List<Testimony> findRandomActive(int limit) {
        return testimonyDao.findRandomActive(limit);
    }

    @Override
    public void approve(Long id) {
        Testimony t = getOrThrow(id);
        t.setStatus(Status.PUBLISHED);
        t.setActive(true);
        testimonyDao.save(t);
    }

    @Override
    public void reject(Long id) {
        Testimony t = getOrThrow(id);
        t.setStatus(Status.REJECTED);
        t.setActive(false);
        testimonyDao.save(t);
    }

    @Override
    public void activate(Long id) {
        Testimony t = getOrThrow(id);
        t.setActive(true);
        testimonyDao.save(t);
    }

    @Override
    public void deactivate(Long id) {
        Testimony t = getOrThrow(id);
        t.setActive(false);
        testimonyDao.save(t);
    }

    @Override
    public void delete(Long id) {
        if (!testimonyDao.existsById(id)) throw new IllegalArgumentException("Testimony not found: " + id);
        testimonyDao.deleteById(id);
    }

    @Override @Transactional(readOnly = true)
    public long countByStatus(Status status) { return testimonyDao.countByStatus(status); }

    private Testimony getOrThrow(Long id) {
        return testimonyDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Testimony not found: " + id));
    }
}