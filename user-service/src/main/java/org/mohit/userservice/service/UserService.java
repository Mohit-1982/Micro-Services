package org.mohit.userservice.service;

import lombok.RequiredArgsConstructor;
import org.mohit.userservice.dto.UserRequest;
import org.mohit.userservice.dto.UserResponse;
import org.mohit.userservice.entity.User;
import org.mohit.userservice.exception.DuplicateEmailException;
import org.mohit.userservice.exception.UserNotFoundException;
import org.mohit.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public UserResponse createUser(UserRequest userRequest) {

        String email = normalizeEmail(userRequest.email());

        if (userRepository.existsByEmail(email)) {

            throw new DuplicateEmailException("User already exists with email : " + email);
        }

        User user = new User();

        user.setName(userRequest.name().trim());
        user.setEmail(email);
        user.setPhone(userRequest.phone());

        User savedUser = userRepository.save(user);

        return mapToUserResponse(savedUser);
    }

    public UserResponse getUserById(Long id) {

        User user = userRepository
                .findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("user does not exists with id : " + id));

        return mapToUserResponse(user);
    }

    public List<UserResponse> getAllUsers() {

        return userRepository
                .findAll()
                .stream()
                .map(this::mapToUserResponse)
                .toList();
    }

    @Transactional
    public UserResponse updateUser(Long id, UserRequest userRequest) {

        User user = userRepository
                .findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("user does not exists with id : " + id));

        String email = normalizeEmail(userRequest.email());

        if (userRepository.existsByEmailAndIdNot(email, id)) {

            throw new DuplicateEmailException("Email already used by another user");
        }

        user.setName(userRequest.name().trim());
        user.setEmail(email);
        user.setPhone(userRequest.phone());

        User updatedUser = userRepository.save(user);

        return mapToUserResponse(updatedUser);
    }

    @Transactional
    public void deleteUser(Long id) {

        User user = userRepository
                .findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException("user does not exists with id : " + id));

        userRepository.delete(user);
    }

    private String normalizeEmail(String email) {

        return email.trim().toLowerCase(Locale.ROOT);
    }

    private UserResponse mapToUserResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone()
        );
    }
}
