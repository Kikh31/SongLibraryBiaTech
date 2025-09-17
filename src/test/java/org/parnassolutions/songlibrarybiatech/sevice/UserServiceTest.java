package org.parnassolutions.songlibrarybiatech.sevice;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.parnassolutions.songlibrarybiatech.dto.request.UserRequest;
import org.parnassolutions.songlibrarybiatech.dto.request.UserUpdateRequest;
import org.parnassolutions.songlibrarybiatech.dto.response.UserResponse;
import org.parnassolutions.songlibrarybiatech.entity.User;
import org.parnassolutions.songlibrarybiatech.repository.UserRepository;
import org.parnassolutions.songlibrarybiatech.service.FileService;
import org.parnassolutions.songlibrarybiatech.service.PlaylistService;
import org.parnassolutions.songlibrarybiatech.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    private static final Long USER_ID = 1L;
    private static final Long NON_EXISTING_ID = 9999L;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PlaylistService playlistService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private FileService fileService;

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_withValidRequest_returnsUserResponse() {
        UserRequest userRequest = new UserRequest("userEmail", "userName", "userPassword", "userPictureFileName");

        when(fileService.getImagePresignedUrl(any(String.class))).thenReturn("userPictureUrl");
        when(passwordEncoder.encode(any(String.class))).thenReturn("passwordHash");
        when(userRepository.save(any(User.class))).thenAnswer(args -> {
            User u = args.getArgument(0);
            u.setId(USER_ID);
            return u;
        });


        UserResponse response = userService.createUser(userRequest);

        verify(userRepository).save(any(User.class));
        assertEquals(USER_ID, response.id());
        assertEquals("userEmail", response.email());
        assertEquals("userName", response.username());
        assertEquals("userPictureUrl", response.profilePictureUrl());

    }

    @Test
    void getUserById_withExistingId_returnsUserResponse() {
        User user = new User(USER_ID, "userEmail", "userName", "userPassword", "userPictureFileName", List.of());

        when(fileService.getImagePresignedUrl(any(String.class))).thenReturn("userPictureUrl");
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

        UserResponse response = userService.getUserById(USER_ID);

        assertEquals(USER_ID, response.id());
        assertEquals("userEmail", response.email());
        assertEquals("userName", response.username());
        assertEquals("userPictureUrl", response.profilePictureUrl());
    }

    @Test
    void getUserById_withNonExistingId_throwsEntityNotFoundException() {
        when(userRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.getUserById(NON_EXISTING_ID));
    }

    @Test
    void getAllUsers_withExistingUsers_returnsUserResponses() {
        User user1 = new User(1L, "userEmail1", "userName1", "userPassword1", "userPictureFileName1", List.of());
        User user2 = new User(2L, "userEmail2", "userName2", "userPassword2", "userPictureFileName2", List.of());

        when(fileService.getImagePresignedUrl(any(String.class))).thenReturn("userPictureUrl");
        when(userRepository.findAll()).thenReturn(List.of(user1, user2));

        List<UserResponse> responses = userService.getAllUsers();

        assertEquals(2, responses.size());
    }

    @Test
    void getAllUsers_withNonExistingUsers_returnsEmptyList() {
        when(userRepository.findAll()).thenReturn(List.of());

        List<UserResponse> responses = userService.getAllUsers();

        assertEquals(0, responses.size());
    }

    @Test
    void updateUser_withValidRequest_returnsUpdatedUserResponse() {
        User oldUser = new User(USER_ID, "oldUserEmail", "oldUserName", "oldUserPassword", "oldUserPictureFileName", List.of());
        UserUpdateRequest userRequest = new UserUpdateRequest("newUserEmail", "newUserName", "newUserPassword", "newUserPictureFileName");

        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(oldUser));
        when(fileService.getImagePresignedUrl(any(String.class))).thenReturn("newUserPictureUrl");
        when(passwordEncoder.encode(any(String.class))).thenReturn("newPasswordHash");
        when(userRepository.save(any(User.class))).thenAnswer(args -> args.getArgument(0));

        UserResponse response = userService.updateUser(USER_ID, userRequest);

        assertEquals(USER_ID, response.id());
        assertEquals("newUserEmail", response.email());
        assertEquals("newUserName", response.username());
        assertEquals("newUserPictureUrl", response.profilePictureUrl());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void updateUser_withNonExistingId_throwsEntityNotFoundException() {
        UserUpdateRequest userRequest = new UserUpdateRequest("newUserEmail", null, null, null);

        when(userRepository.findById(NON_EXISTING_ID)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> userService.updateUser(NON_EXISTING_ID, userRequest));
    }

    @Test
    void deleteUser_withExistingId_deletesSuccessfully() {
        when(userRepository.existsById(USER_ID)).thenReturn(true);

        userService.deleteUser(USER_ID);

        verify(userRepository).deleteById(USER_ID);
    }

    @Test
    void deleteUser_withNonExistingId_throwsEntityNotFoundException() {
        when(userRepository.existsById(NON_EXISTING_ID)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> userService.deleteUser(NON_EXISTING_ID));
    }
}
