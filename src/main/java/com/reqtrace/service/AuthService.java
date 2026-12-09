package com.reqtrace.service;

import com.reqtrace.dto.LoginRequest;
import com.reqtrace.dto.RegisterRequest;
import com.reqtrace.dto.UserDTO;
import com.reqtrace.exception.BadRequestException;
import com.reqtrace.exception.ResourceNotFoundException;
import com.reqtrace.model.User;
import com.reqtrace.model.enums.Role;
import com.reqtrace.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final AuditService auditService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       SecurityContextRepository securityContextRepository,
                       AuditService auditService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.auditService = auditService;
    }

    public UserDTO login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername().trim(), request.getPassword())
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        User user = userRepository.findByUsernameIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return UserDTO.fromEntity(user);
    }

    @Transactional
    public UserDTO register(RegisterRequest request, boolean allowAdminRole) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new BadRequestException("Username '" + username + "' is already taken");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("Email '" + email + "' is already registered");
        }

        Role requestedRole = request.getRole() != null ? request.getRole() : Role.ANALYST;
        if (!allowAdminRole && requestedRole == Role.ADMIN) {
            throw new BadRequestException("Self-registration as ADMIN is not permitted. Choose ANALYST or TESTER.");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName().trim());
        user.setRole(requestedRole);
        user.setActive(true);

        User saved = userRepository.save(user);
        auditService.log("USER", saved.getId(), saved.getUsername(), "CREATED",
                "Registered user " + saved.getUsername() + " with role " + saved.getRole(),
                allowAdminRole ? auditService.getCurrentUsername() : saved.getUsername());
        return UserDTO.fromEntity(saved);
    }

    public UserDTO getCurrentUser() {
        return UserDTO.fromEntity(getCurrentUserEntity());
    }

    public User getCurrentUserEntity() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new ResourceNotFoundException("No authenticated user");
        }
        return userRepository.findByUsernameIgnoreCase(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }

    public List<UserDTO> listAllUsers() {
        return userRepository.findAll().stream()
                .map(UserDTO::fromEntity)
                .toList();
    }

    @Transactional
    public UserDTO updateUserRole(Long id, Role role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        Role oldRole = user.getRole();
        user.setRole(role);
        User saved = userRepository.save(user);
        auditService.log("USER", saved.getId(), saved.getUsername(), "UPDATED",
                "Changed role for " + saved.getUsername() + " from " + oldRole + " to " + role);
        return UserDTO.fromEntity(saved);
    }

    @Transactional
    public UserDTO updateUserStatus(Long id, boolean active) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        user.setActive(active);
        User saved = userRepository.save(user);
        auditService.log("USER", saved.getId(), saved.getUsername(), "UPDATED",
                (active ? "Activated" : "Deactivated") + " user " + saved.getUsername());
        return UserDTO.fromEntity(saved);
    }
}
