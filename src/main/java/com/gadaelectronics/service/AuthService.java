package com.gadaelectronics.service;

import com.gadaelectronics.dto.auth.AuthResponse;
import com.gadaelectronics.dto.auth.LoginRequest;
import com.gadaelectronics.dto.auth.RegisterRequest;
import com.gadaelectronics.entity.Cart;
import com.gadaelectronics.entity.Role;
import com.gadaelectronics.entity.User;
import com.gadaelectronics.exception.BadRequestException;
import com.gadaelectronics.repository.CartRepository;
import com.gadaelectronics.repository.UserRepository;
import com.gadaelectronics.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email already registered");
        }

        User user = User.builder()
                .name(request.name())
                .email(request.email().toLowerCase())
                .password(passwordEncoder.encode(request.password()))
                .phone(request.phone())
                .age(request.age())
                .role(Role.USER)
                .build();
        User saved = userRepository.save(user);

        cartRepository.save(Cart.builder().user(saved).build());

        return AuthResponse.bearer(jwtService.generateToken(saved));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadRequestException("Invalid credentials");
        }
        return AuthResponse.bearer(jwtService.generateToken(user));
    }
}

