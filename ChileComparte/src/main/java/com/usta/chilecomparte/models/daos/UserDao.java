package com.usta.chilecomparte.daos;

import com.usta.chilecomparte.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserDao extends JpaRepository<User, Long> {

    // Buscar por email (login / validación de unicidad)
    Optional<User> findByEmail(String email);

    // Verificar si el email ya está registrado
    boolean existsByEmail(String email);

    // Listar solo usuarios activos
    List<User> findByActiveTrue();

    // Buscar usuario con sus roles cargados en una sola query (evita N+1)
    @Query("SELECT u FROM User u JOIN FETCH u.roles WHERE u.email = :email")
    Optional<User> findByEmailWithRoles(@Param("email") String email);
}