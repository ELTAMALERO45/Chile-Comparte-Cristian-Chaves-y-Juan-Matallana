package com.usta.chilecomparte.models.services;

import com.usta.chilecomparte.models.daos.RoleDao;
import com.usta.chilecomparte.daos.UserDao;
import com.usta.chilecomparte.entities.Role;
import com.usta.chilecomparte.entities.User;
import com.usta.chilecomparte.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserDao userDao;

    @Autowired
    private RoleDao roleDao;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ── CRUD básico ────────────────────────────────────────────────────────────

    @Override
    public User save(User user) {
        return userDao.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userDao.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userDao.findByEmailWithRoles(email);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userDao.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAllActive() {
        return userDao.findByActiveTrue();
    }

    @Override
    public void delete(Long id) {
        if (!userDao.existsById(id)) {
            throw new IllegalArgumentException("User not found with ID: " + id);
        }
        userDao.deleteById(id);
    }

    // ── Registro ───────────────────────────────────────────────────────────────

    @Override
    public User register(User user, String roleName) {
        if (existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException(
                    "The email '" + user.getEmail() + "' is already registered.");
        }

        // Encriptar contraseña antes de persistir
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setActive(true);

        // Asignar rol (crear si no existe)
        Role role = roleDao.findByName(roleName)
                .orElseGet(() -> roleDao.save(new Role(roleName, "Role " + roleName)));

        user.getRoles().add(role);

        return userDao.save(user);
    }

    // ── Gestión de contraseña ──────────────────────────────────────────────────

    @Override
    public boolean changePassword(Long id, String currentPassword, String newPassword) {
        User user = userDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            return false; // Contraseña actual incorrecta
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userDao.save(user);
        return true;
    }

    // ── Activación ─────────────────────────────────────────────────────────────

    @Override
    public void activate(Long id) {
        User user = userDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));
        user.setActive(true);
        userDao.save(user);
    }

    @Override
    public void deactivate(Long id) {
        User user = userDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));
        user.setActive(false);
        userDao.save(user);
    }

    // ── Validaciones ───────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userDao.existsByEmail(email);
    }
}