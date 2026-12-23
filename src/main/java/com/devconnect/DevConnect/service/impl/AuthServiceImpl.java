package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.auth.AuthResponseDTO;
import com.devconnect.DevConnect.dto.auth.LoginRequestDTO;
import com.devconnect.DevConnect.dto.auth.RegisterRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.EmailAlreadyExistsException;
import com.devconnect.DevConnect.exception.InvalidCredentialsException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.User;
import com.devconnect.DevConnect.model.UserRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.UserRepository;
import com.devconnect.DevConnect.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final DeveloperRepository developerRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository userRepository,
                           DeveloperRepository developerRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.developerRepository = developerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO registerRequest) {
        String normalizedEmail = registerRequest.getEmail().toLowerCase().trim();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }

        String phoneNumber = registerRequest.getPhoneNumber();
        if (phoneNumber != null && !phoneNumber.isBlank()
                && developerRepository.findByPhoneNumber(phoneNumber.trim()).isPresent()) {
            throw new DuplicateResourceException("Developer", "phoneNumber", phoneNumber.trim());
        }

        Developer developer = developerRepository.findByEmail(normalizedEmail)
                .orElseGet(() -> {
                    Developer dev = new Developer();
                    dev.setEmail(normalizedEmail);
                    dev.setName(registerRequest.getName().trim());
                    if (phoneNumber != null && !phoneNumber.isBlank()) {
                        dev.setPhoneNumber(phoneNumber.trim());
                    }
                    if (registerRequest.getBio() != null && !registerRequest.getBio().isBlank()) {
                        dev.setBio(registerRequest.getBio().trim());
                    }
                    return dev;
                });

        String passwordHash = passwordEncoder.encode(registerRequest.getPassword());

        User user = new User();
        user.setEmail(normalizedEmail);
        user.setRole(UserRole.DEVELOPER);
        user.setPasswordHash(passwordHash);
        user.setDeveloper(developer);

        User createdUser = userRepository.save(user);

        return AuthResponseDTO.of(
                createdUser.getId(),
                createdUser.getEmail(),
                createdUser.getRole().name(),
                "Welcome to DevConnect. Registration successful"
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginRequestDTO loginRequest) {
        String normalizedEmail = loginRequest.getEmail().toLowerCase().trim();
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        return AuthResponseDTO.of(
                user.getId(),
                user.getEmail(),
                user.getRole().name(),
                "Login successful"
        );
    }
}
