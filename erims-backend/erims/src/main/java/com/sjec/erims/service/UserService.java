package com.sjec.erims.service;

import com.sjec.erims.domain.Role;
import com.sjec.erims.domain.User;
import com.sjec.erims.dto.Dtos.CreateUserRequest;
import com.sjec.erims.dto.Dtos.UserResponse;
import com.sjec.erims.exception.ApiException;
import com.sjec.erims.repository.RoleRepository;
import com.sjec.erims.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;
    private final AuditService audit;

    private Role resolveRole(String input) {
        String n = input.trim().toUpperCase();
        if (!n.startsWith("ROLE_")) n = "ROLE_" + n;
        return roles.findByName(n).orElseThrow(() -> ApiException.badRequest("Invalid role"));
    }

    @Transactional
    public UserResponse create(CreateUserRequest r, Long adminId) {
        Role role = resolveRole(r.role());
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) throw ApiException.conflict("Email already exists");
        if (users.existsByUsername(r.username().trim())) throw ApiException.conflict("Username already exists");
        User u = new User();
        u.setUsername(r.username().trim());
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(r.password()));
        u.setRole(role);
        u.setActive(true);
        User saved = users.save(u);
        audit.log(adminId, "USER", "CREATE", "Created user id=" + saved.getId() + " role=" + role.getName());
        return UserResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> list() {
        return users.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional
    public UserResponse setActive(Long id, boolean active, Long adminId) {
        User u = users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
        if (u.getId().equals(adminId) && !active) throw ApiException.badRequest("You cannot disable your own account");
        u.setActive(active);
        audit.log(adminId, "USER", "UPDATE", (active ? "Enabled" : "Disabled") + " user id=" + id);
        return UserResponse.from(u);
    }

    @Transactional
    public UserResponse setRole(Long id, String role, Long adminId) {
        User u = users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
        Role r = resolveRole(role);
        u.setRole(r);
        audit.log(adminId, "USER", "UPDATE", "Changed role of user id=" + id + " to " + r.getName());
        return UserResponse.from(u);
    }
}
