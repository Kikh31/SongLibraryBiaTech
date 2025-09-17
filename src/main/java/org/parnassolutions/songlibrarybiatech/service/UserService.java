package org.parnassolutions.songlibrarybiatech.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.parnassolutions.songlibrarybiatech.dto.request.UserRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.UserUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.UserResponse;
import org.parnassolutions.songlibrarybiatech.entity.User;
import org.parnassolutions.songlibrarybiatech.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PlaylistService playlistService;
    private final PasswordEncoder passwordEncoder;
    private final FileService fileService;

    @Transactional
    public UserResponse createUser(UserRequest request) {
        User user = new User();
        user.setEmail(request.email());
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setProfilePictureFileName(request.profilePictureFileName());

        User userSaved = userRepository.save(user);
        return mapUserEntityToResponse(userSaved);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("User with id " + id + " not found"));

        return mapUserEntityToResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapUserEntityToResponse)
                .toList();
    }

    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("User with id " + id + " not found"));

        if (request.email() != null) {
            user.setEmail(request.email());
        }

        if (request.username() != null) {
            user.setUsername(request.username());
        }

        if (request.password() != null) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }

        if (request.profilePictureFileName() != null) {
            user.setProfilePictureFileName(request.profilePictureFileName());
        }

        User userUpd = userRepository.save(user);
        return mapUserEntityToResponse(userUpd);
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User with id " + id + " not found");
        }

        userRepository.deleteById(id);
    }

    public UserResponse mapUserEntityToResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                user.getProfilePictureFileName() != null ? fileService.getImagePresignedUrl(user.getProfilePictureFileName()) : null,
                user.getPlaylists().stream()
                        .map(playlistService::mapPlaylistEntityToResponse)
                        .toList()
        );
    }
}
