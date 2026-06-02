package com.vms.service;
import com.vms.dto.request.LoginRequest;
import com.vms.dto.request.RegisterRequest;
import com.vms.dto.response.AuthResponse;
import com.vms.entity.User;
import com.vms.repository.UserRepository;
import com.vms.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Business Rule 1: Email must be unique
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered: " + request.getEmail());
        }

        // Business Rule 2: Phone must be unique (if provided)
        if (request.getPhone() != null && !request.getPhone().isEmpty()
                && userRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("Phone number already registered");
        }

        // Build User entity from request DTO
        User user = User.builder()
            .fullname(request.getFullname())
            .email(request.getEmail())
            // HASH the password — never store plain text!
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .phone(request.getPhone())
            .role(User.Role.valueOf(request.getRole().toUpperCase()))
            .status(User.UserStatus.ACTIVE)
            .build();

        // Save to database
        User savedUser = userRepository.save(user);

        // Generate JWT token for immediate login after registration
        String token = jwtUtils.generateTokenFromEmail(savedUser.getEmail());

        return AuthResponse.builder()
            .token(token)
            .tokenType("Bearer")
            .userId(savedUser.getId())
            .email(savedUser.getEmail())
            .fullName(savedUser.getFullname())
            .role(savedUser.getRole().name())
            .message("Registration successful! Welcome to VMS.")
            .build();
    }

    public AuthResponse login(LoginRequest request) {
        // Spring Security's AuthenticationManager validates email + password
        // It internally calls UserDetailsServiceImpl.loadUserByUsername()
        // Then compares BCrypt hashes
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getEmail(),
                request.getPassword()
            )
        );

        // If we reach here, authentication was successful (no exception thrown)
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new RuntimeException("User not found"));

        // Generate JWT token
        String token = jwtUtils.generateJwtToken(authentication);

        return AuthResponse.builder()
            .token(token)
            .tokenType("Bearer")
            .userId(user.getId())
            .email(user.getEmail())
            .fullName(user.getFullname())
            .role(user.getRole().name())
            .message("Login successful!")
            .build();
    }
}

