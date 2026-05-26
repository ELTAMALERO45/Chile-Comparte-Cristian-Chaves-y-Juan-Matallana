package com.usta.chilecomparte.models.daos;

import com.usta.chilecomparte.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleDao extends JpaRepository<Role, Long> {

    // Buscar rol por nombre (ej: "ROLE_ADMIN", "ROLE_USER")
    Optional<Role> findByName(String name);

    // Verificar si el nombre ya existe
    boolean existsByName(String name);
}