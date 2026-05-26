package com.usta.chilecomparte.models.services;

import com.usta.chilecomparte.daos.ContactRequestDao;
import com.usta.chilecomparte.entities.ContactRequest;
import com.usta.chilecomparte.models.services.ContactRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ContactRequestServiceImpl implements ContactRequestService {

    @Autowired
    private ContactRequestDao contactRequestDao;

    // ── CRUD ───────────────────────────────────────────────────────────────────

    @Override
    public ContactRequest save(ContactRequest contactRequest) {
        return contactRequestDao.save(contactRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ContactRequest> findById(Long id) {
        return contactRequestDao.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContactRequest> findAll() {
        return contactRequestDao.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContactRequest> findUnread() {
        return contactRequestDao.findByReadFalseOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContactRequest> findByPurpose(String purpose) {
        return contactRequestDao.findByPurposeOrderByCreatedAtDesc(purpose);
    }

    // ── Lógica de negocio ──────────────────────────────────────────────────────

    @Override
    public void markAsRead(Long id) {
        if (!contactRequestDao.existsById(id)) {
            throw new IllegalArgumentException("Contact request not found with ID: " + id);
        }
        contactRequestDao.markAsRead(id);
    }

    @Override
    public void delete(Long id) {
        if (!contactRequestDao.existsById(id)) {
            throw new IllegalArgumentException("Contact request not found with ID: " + id);
        }
        contactRequestDao.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread() {
        return contactRequestDao.countByReadFalse();
    }
}