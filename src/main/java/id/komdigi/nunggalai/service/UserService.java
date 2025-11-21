package id.komdigi.nunggalai.service;

import id.komdigi.nunggalai.dto.UserRequest;
import id.komdigi.nunggalai.dto.UserResponse;
import id.komdigi.nunggalai.model.User;
import id.komdigi.nunggalai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import id.komdigi.nunggalai.exception.ResourceNotFoundException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public List<UserResponse> findAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapUserToUserResponse)
                .collect(Collectors.toList());
    }

    public UserResponse findUserById(Long id) {
        return userRepository.findById(id)
                .map(this::mapUserToUserResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
    }

    public UserResponse createUser(UserRequest userRequest) {
        User user = new User();
        user.setFullName(userRequest.getFullName());
        user.setEmail(userRequest.getEmail());
        user.setPassword(userRequest.getPassword()); // In a real app, this should be encoded
        user.setPhotoUrl(userRequest.getPhotoUrl());
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        User savedUser = userRepository.save(user);
        return mapUserToUserResponse(savedUser);
    }

    public UserResponse updateUser(Long id, UserRequest userRequest) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));

        user.setFullName(userRequest.getFullName());
        user.setEmail(userRequest.getEmail());
        // password should only be updated if explicitly provided and encoded
        if (userRequest.getPassword() != null && !userRequest.getPassword().isEmpty()) {
            user.setPassword(userRequest.getPassword()); // In a real app, this should be encoded
        }
        user.setPhotoUrl(userRequest.getPhotoUrl());
        user.setUpdatedAt(LocalDateTime.now());
        User updatedUser = userRepository.save(user);
        return mapUserToUserResponse(updatedUser);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id " + id);
        }
        userRepository.deleteById(id);
    }

    public Optional<UserResponse> findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(this::mapUserToUserResponse);
    }

    private UserResponse mapUserToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setPhotoUrl(user.getPhotoUrl());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());
        return response;
    }
}
