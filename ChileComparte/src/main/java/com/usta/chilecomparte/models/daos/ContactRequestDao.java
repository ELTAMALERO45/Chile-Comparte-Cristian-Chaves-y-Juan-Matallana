package com.usta.chilecomparte.daos;

import com.usta.chilecomparte.entities.ContactRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContactRequestDao extends JpaRepository<ContactRequest, Long> {

    // Listar todas las solicitudes no leídas (panel admin, más recientes primero)
    List<ContactRequest> findByReadFalseOrderByCreatedAtDesc();

    // Listar todas las solicitudes leídas
    List<ContactRequest> findByReadTrueOrderByCreatedAtDesc();

    // Todas las solicitudes ordenadas por fecha
    List<ContactRequest> findAllByOrderByCreatedAtDesc();

    // Filtrar por finalidad (ej: "EDIFICA", "EMPRESAS")
    List<ContactRequest> findByPurposeOrderByCreatedAtDesc(String purpose);

    // Contar no leídas (badge de notificaciones en el menú admin)
    long countByReadFalse();

    // Marcar como leída directamente en BD sin cargar el objeto completo
    @Modifying
    @Query("UPDATE ContactRequest c SET c.read = true WHERE c.id = :id")
    void markAsRead(@Param("id") Long id);
}