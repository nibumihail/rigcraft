package com.rigcraft.service;

import com.rigcraft.dto.RegisterRequest;
import com.rigcraft.entity.Role;
import com.rigcraft.entity.User;
import com.rigcraft.exception.BusinessException;
import com.rigcraft.exception.ResourceNotFoundException;
import com.rigcraft.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizatorul cu ID " + id + " nu exista."));
    }

    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizatorul '" + username + "' nu exista."));
    }

    @Transactional
    public User register(RegisterRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("Parolele nu coincid.");
        }
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException("Username-ul '" + username + "' este deja folosit.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("Email-ul '" + email + "' este deja inregistrat.");
        }

        User user = User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.VIEWER)
                .enabled(true)
                .build();

        return userRepository.save(user);
    }

    @Transactional
    public User updateRole(Long userId, Role newRole, String currentUsername) {
        User user = findById(userId);
        if (user.getUsername().equals(currentUsername)) {
            throw new BusinessException("Nu iti poti modifica propriul rol.");
        }
        user.setRole(newRole);
        return userRepository.save(user);
    }

    @Transactional
    public User toggleEnabled(Long userId, String currentUsername) {
        User user = findById(userId);
        if (user.getUsername().equals(currentUsername)) {
            throw new BusinessException("Nu iti poti dezactiva propriul cont.");
        }
        user.setEnabled(!user.isEnabled());
        return userRepository.save(user);
    }
}