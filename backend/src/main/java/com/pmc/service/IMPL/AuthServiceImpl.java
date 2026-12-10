
package com.pmc.service.IMPL;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pmc.dto.RegisterRequestDTO;
import com.pmc.entity.Role;
import com.pmc.entity.User;
import com.pmc.entity.UserStatus;
import com.pmc.repository.UserRepository;
import com.pmc.service.AuthService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public String registerTeacher(RegisterRequestDTO request) {

        String email = request.getEmail().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "An account with this email already exists");
        }

        User user = new User();

        user.setFullName(request.getFullName().trim());
        user.setEmail(email.toLowerCase());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

      
        user.setRole(Role.TEACHER);
        user.setStatus(UserStatus.PENDING);

        userRepository.save(user);

        return "Registration successful. Please wait for admin approval.";
    }
}
