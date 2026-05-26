package com.usta.chilecomparte.config;

import com.usta.chilecomparte.entities.Role;
import com.usta.chilecomparte.entities.User;
import com.usta.chilecomparte.models.daos.RoleDao;
import com.usta.chilecomparte.daos.UserDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea el administrador fijo al iniciar la aplicación.
 * El correo y la contraseña están definidos aquí y no pueden
 * modificarse desde ninguna pantalla de la app.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    // ── Credenciales del admin ─────────────────────────────────────────────────
    private static final String ADMIN_EMAIL    = "admin@chilecomparte.com";
    private static final String ADMIN_PASSWORD = "Admin2025!";
    private static final String ADMIN_NAME     = "Administrador";
    // ──────────────────────────────────────────────────────────────────────────

    @Autowired
    private UserDao userDao;

    @Autowired
    private RoleDao roleDao;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // 1. Crear rol ROLE_ADMIN si no existe
        Role adminRole = roleDao.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleDao.save(new Role("ROLE_ADMIN", "Administrador del sitio")));

        // 2. Crear rol ROLE_USER si no existe
        roleDao.findByName("ROLE_USER")
                .orElseGet(() -> roleDao.save(new Role("ROLE_USER", "Usuario registrado")));

        // 3. Crear el admin fijo solo si no existe aún
        if (!userDao.existsByEmail(ADMIN_EMAIL)) {
            User admin = new User(ADMIN_NAME, ADMIN_EMAIL,
                    passwordEncoder.encode(ADMIN_PASSWORD));
            admin.setActive(true);
            admin.getRoles().add(adminRole);
            userDao.save(admin);

            System.out.println("✅ Admin creado: " + ADMIN_EMAIL);
        }
    }
}