package com.usta.chilecomparte.models.services;

import com.usta.chilecomparte.entities.ContactRequest;

import java.util.List;
import java.util.Optional;

public interface ContactRequestService {

    ContactRequest save(ContactRequest contactRequest);
    Optional<ContactRequest> findById(Long id);
    List<ContactRequest> findAll();
    List<ContactRequest> findUnread();
    List<ContactRequest> findByPurpose(String purpose);
    void markAsRead(Long id);
    void delete(Long id);
    long countUnread();
}