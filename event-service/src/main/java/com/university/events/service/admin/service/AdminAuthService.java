package com.university.events.service.admin.service;

import com.university.events.service.admin.AdminUser;
import com.university.events.service.admin.AdminUserRepository;
import com.university.events.service.admin.CreateAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import com.university.events.service.admin.dto.AuthResult;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AdminAuthService {

    private final AdminUserRepository  adminUserRepository;

    @Value("${admin.username:admin}")
    private String adminUsername;

    @Value("${admin.password:admin123}")
    private String adminPassword;

    public AdminAuthService(AdminUserRepository repo) {
        this.adminUserRepository = repo;
    }

    private final Map<String, Long> tokenStore = new ConcurrentHashMap<>();
    private final Map<String, String> tokenToUsername = new ConcurrentHashMap<>();
    private final Map<String, Long> tokenToId = new ConcurrentHashMap<>();
    private final Map<String, String> tokenToRole = new ConcurrentHashMap<>();

    public AuthResult login(String username, String password) {
        // Try DB first
        Optional<AdminUser> userOpt = adminUserRepository.findByUsername(username);
        String token = null;
        Long id = null;
        String role = null;

        if (userOpt.isPresent()) {
            com.university.events.service.admin.AdminUser user = userOpt.get();
            if (BCrypt.checkpw(password, user.getPassword())) {
                token = createToken();
                id = user.getId();
                role = user.getRole();
            } else {
                return null;
            }
        } else {
            // Fallback to properties (not secure, dev only)
            if (adminUsername.equals(username) && adminPassword.equals(password)) {
                token = createToken();
                role = "ADMIN";
            } else {
                return null;
            }
        }

        long expiresAt = getExpiresAt(token);
        return new AuthResult(token, expiresAt, id, username, role);
    }

    private String createToken() {
        String token = UUID.randomUUID().toString();
        long expiresAt = Instant.now().plus(1, ChronoUnit.HOURS).toEpochMilli();
        tokenStore.put(token, expiresAt);
        return token;
    }

    public boolean validateToken(String token) {
        Long expiresAt = tokenStore.get(token);
        if (expiresAt == null) return false;
        if (Instant.now().toEpochMilli() > expiresAt) {
            tokenStore.remove(token);
            return false;
        }
        return true;
    }

    public long getExpiresAt(String token) {
        return tokenStore.getOrDefault(token, 0L);
    }

    public String getUsernameForToken(String token) {
        return tokenToUsername.get(token);
    }

    public Long getIdForToken(String token) {
        return tokenToId.get(token);
    }

    public String getRoleForToken(String token) {
        return tokenToRole.get(token);
    }


    public AdminUser createUser(CreateAdmin request){
        AdminUser adminUser = new AdminUser();
        adminUser.setUsername(request.getUsername());
        String hashedPassword = BCrypt.hashpw(request.getPassword(), BCrypt.gensalt());
        adminUser.setPassword(hashedPassword);
        adminUser.setCreatedAt(Instant.now());
        adminUser.setCreatedBy(request.getCreatedBy());
        adminUser.setRole(request.getRole());
        return adminUserRepository.save(adminUser);
    }

    public List<AdminUser> getAllUsers() {
        return adminUserRepository.findAll();
    }

    public void deleteUser(Long id) {
        adminUserRepository.deleteById(id);
    }
}
