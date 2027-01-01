package it.zhijieli.refurb_trace.user;

import it.zhijieli.refurb_trace.user.dto.*;
import it.zhijieli.refurb_trace.user.exception.EmailAlreadyExistsException;
import it.zhijieli.refurb_trace.user.exception.IncorrectCurrentPasswordException;
import it.zhijieli.refurb_trace.user.exception.SelfDeactivationException;
import it.zhijieli.refurb_trace.user.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    @Test
    void shouldReturnUserWhenIdExists() {
        User user = new User(
                "Mario",
                "Rossi",
                "mario@gmail.com",
                "123.com",
                Role.OPERATOR
        );

        UserResponse expectedResponse = new UserResponse(
                1L,
                "Mario",
                "Rossi",
                "mario@gmail.com",
                Role.OPERATOR,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(expectedResponse);

        UserResponse actualResponse = userService.getUserById(1L);

        assertThat(actualResponse).isEqualTo(expectedResponse);

        verify(userMapper).toResponse(user);
        verify(userRepository).findById(1L);
    }

    @Test
    void shouldThrowUserNotFoundExceptionWhenIdDoesNotExist() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(1L))
                .isInstanceOf(UserNotFoundException.class);

        verify(userMapper, never()).toResponse(any());
    }

    // ----------------------------------------------

    @Test
    void shouldThrowEmailAlreadyExistsExceptionWhenEmailExists() {
        CreateUserRequest createUserRequest = new CreateUserRequest(
                "Mario",
                "Rossi",
                "mario@gmail.com",
                "123.com",
                Role.OPERATOR
        );

        when(userRepository.existsByEmail(createUserRequest.email())).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(createUserRequest))
                .isInstanceOf(EmailAlreadyExistsException.class);

        verifyNoInteractions(passwordEncoder, userMapper);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldCreateUserWhenEmailDoesNotExist() {
        CreateUserRequest createUserRequest = new CreateUserRequest(
                "Mario",
                "Rossi",
                "mario@gmail.com",
                "123.com",
                Role.OPERATOR
        );

        User savedUser  = new User(
                "Mario",
                "Rossi",
                "mario@gmail.com",
                "123456",
                Role.OPERATOR
        );

        UserResponse expectedResponse = new UserResponse(
                1L,
                "Mario",
                "Rossi",
                "mario@gmail.com",
                Role.OPERATOR,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(userRepository.existsByEmail(createUserRequest.email())).thenReturn(false);
        when(passwordEncoder.encode(createUserRequest.password())).thenReturn("123456");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(userMapper.toResponse(savedUser)).thenReturn(expectedResponse);

        UserResponse actualResponse = userService.createUser(createUserRequest);

        assertThat(actualResponse).isEqualTo(expectedResponse);

        verify(userRepository).save(userCaptor.capture());

        User capturedUser = userCaptor.getValue();
        assertThat(capturedUser.getFirstName()).isEqualTo(createUserRequest.firstName());
        assertThat(capturedUser.getLastName()).isEqualTo(createUserRequest.lastName());
        assertThat(capturedUser.getEmail()).isEqualTo(createUserRequest.email());
        assertThat(capturedUser.getPasswordHash()).isEqualTo("123456");
        assertThat(capturedUser.getRole()).isEqualTo(createUserRequest.role());
        assertThat(capturedUser.isActive()).isEqualTo(true);
    }

    // Pagination

    @Test
    void shouldReturnPageOfUsers() {
        PageRequest pageRequest = PageRequest.of(0, 10);

        User user1 = new User(
                "Beta",
                "XXX",
                "beta@gmail.com",
                "123.com",
                Role.OPERATOR
        );

        User user2 = new User(
                "Alfa",
                "YYY",
                "alfa@gmail.com",
                "123.com",
                Role.TECHNICIAN
        );

        UserResponse response1 = new UserResponse(
                1L,
                "Beta",
                "XXX",
                "beta@gmail.com",
                Role.OPERATOR,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        UserResponse response2 = new UserResponse(
                2L,
                "Alfa",
                "YYY",
                "alfa@gmail.com",
                Role.TECHNICIAN,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        List<User> users = List.of(user1, user2);

        Page<User> userPage = new PageImpl<>(users, pageRequest, users.size());

        when(userRepository.findAll(any(Specification.class), eq(pageRequest))).thenReturn(userPage);
        when(userMapper.toResponse(user1)).thenReturn(response1);
        when(userMapper.toResponse(user2)).thenReturn(response2);

        Page<UserResponse> actualPage = userService.getUsers(pageRequest, new UserFilter(null, null, null, null, null));

        assertThat(actualPage.getContent()).containsExactly(response1, response2);
        assertThat(actualPage.getTotalElements()).isEqualTo(2);
        assertThat(actualPage.getTotalPages()).isEqualTo(1);
        assertThat(actualPage.getNumber()).isEqualTo(0);
        assertThat(actualPage.getSize()).isEqualTo(10);
    }

    @Test
    void shouldReturnEmptyPageWhenNoUsersExist() {
        PageRequest pageRequest = PageRequest.of(0, 10);

        when(userRepository.findAll(any(Specification.class), eq(pageRequest))).thenReturn(Page.empty(pageRequest));

        Page<UserResponse> users = userService.getUsers(pageRequest, new UserFilter(null, null, null, null, null));

        assertThat(users.getContent()).isEmpty();
        assertThat(users.getTotalElements()).isEqualTo(0);
        assertThat(users.getTotalPages()).isEqualTo(0);
        assertThat(users.getSize()).isEqualTo(10);

        verifyNoInteractions(userMapper);
    }

    // ------------------------------

    @Test
    void shouldThrowUserNotFoundExceptionWhenUpdatingNonExistingUser() {
        UpdateUserRequest request = new UpdateUserRequest("Beta", "XD", "beta@gmail.com", Role.OPERATOR);

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser(99L, request))
                .isInstanceOf(UserNotFoundException.class);

        verifyNoInteractions(userMapper);
        verify(userRepository, never()).existsByEmailAndIdNot(request.email(), 99L);
        verify(userRepository, never()).flush();
    }

    @Test
    void shouldThrowEmailAlreadyExistsExceptionWhenUpdatingUser() {
        UpdateUserRequest request = new UpdateUserRequest("Beta", "XD", "beta@gmail.com", Role.TECHNICIAN);

        User user = new User("Marco", "Rossi", "marco@gmail.com", "123.com", Role.OPERATOR);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailAndIdNot(request.email(), 1L)).thenReturn(true);

        assertThatThrownBy(() -> userService.updateUser(1L, request))
                .isInstanceOf(EmailAlreadyExistsException.class);
        assertThat(user.getFirstName()).isEqualTo("Marco");
        assertThat(user.getEmail()).isEqualTo("marco@gmail.com");

        verify(userRepository, never()).flush();
        verifyNoInteractions(userMapper);
    }

    @Test
    void shouldUpdateUserSuccessfully() {
        UpdateUserRequest newData = new UpdateUserRequest("Luca", "Verdi", "luca@gmail.com", Role.TECHNICIAN);
        User oldData = new User("Marco", "Rossi", "marco@gmail.com", "123.com", Role.OPERATOR);
        UserResponse userResponse = new UserResponse(
                1L,
                "Luca",
                "Verdi",
                "luca@gmail.com",
                Role.TECHNICIAN,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(oldData));
        when(userRepository.existsByEmailAndIdNot(newData.email(), 1L)).thenReturn(false);
        when(userMapper.toResponse(oldData)).thenReturn(userResponse);

        UserResponse actualResponse = userService.updateUser(1L, newData);

        assertThat(actualResponse).isEqualTo(userResponse);
        assertThat(oldData.getFirstName()).isEqualTo(newData.firstName());
        assertThat(oldData.getLastName()).isEqualTo(newData.lastName());
        assertThat(oldData.getEmail()).isEqualTo(newData.email());
        assertThat(oldData.getRole()).isEqualTo(newData.role());

        verify(userRepository).flush();
        verify(userRepository, never()).save(oldData);
    }

    // ------------------------------------------

    @Test
    void shouldThrowSelfDeactivationExceptionWhenDeactivatingOwnAccount() {
        assertThatThrownBy(() -> userService.deactivateUser(1L, 1L))
                .isInstanceOf(SelfDeactivationException.class);

        verifyNoInteractions(userRepository, userMapper);
    }

    @Test
    void shouldThrowUserNotFoundExceptionWhenDeactivatingNonExistingUser() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deactivateUser(99L, 1L))
                .isInstanceOf(UserNotFoundException.class);

        verifyNoInteractions(userMapper);
        verify(userRepository, never()).flush();
    }

    @Test
    void shouldDeactivateUserSuccessfully() {
        User user = new User("Beta", "XD", "beta@gmail.com", "123.com", Role.OPERATOR);
        UserResponse response = new UserResponse(
                2L,
                "Beta",
                "XD",
                "beta@gmail.com",
                Role.OPERATOR,
                false,
                LocalDateTime.now(),
                LocalDateTime.now());

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(response);

        UserResponse actualResponse = userService.deactivateUser(2L, 1L);

        assertThat(user.isActive()).isFalse();
        assertThat(actualResponse).isEqualTo(response);

        verify(userRepository).flush();
        verify(userRepository, never()).save(user);
    }

    @Test
    void shouldThrowUserNotFoundExceptionWhenActivatingNonExistingUser() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.activateUser(99L))
                .isInstanceOf(UserNotFoundException.class);

        verifyNoInteractions(userMapper);
        verify(userRepository, never()).flush();
    }

    @Test
    void shouldActivateUserSuccessfully() {
        User user = new User("Beta", "XD", "beta@gmail.com", "123.com", Role.OPERATOR);
        user.deactivate();
        UserResponse response = new UserResponse(
                2L,
                "Beta",
                "XD",
                "beta@gmail.com",
                Role.OPERATOR,
                true,
                LocalDateTime.now(),
                LocalDateTime.now());

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(response);

        UserResponse actualResponse = userService.activateUser(2L);

        assertThat(user.isActive()).isTrue();
        assertThat(actualResponse).isEqualTo(response);

        verify(userRepository).flush();
        verify(userRepository, never()).save(user);
    }

    // ----------------------------------------------

    @Test
    void shouldThrowUserNotFoundExceptionWhenChangingPasswordForNonExistingUser() {
        ChangePasswordRequest request = new ChangePasswordRequest("123.com", "123");

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.changePassword(99L, request))
                .isInstanceOf(UserNotFoundException.class);

        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void shouldThrowIncorrectCurrentPasswordExceptionWhenCurrentPasswordIsWrong() {
        User user = new User("A", "B", "ab@gmail.com", "123", Role.OPERATOR);
        ChangePasswordRequest request = new ChangePasswordRequest("321", "123.com");

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())).thenReturn(false);

        assertThatThrownBy(() -> userService.changePassword(2L, request))
                .isInstanceOf(IncorrectCurrentPasswordException.class);
        assertThat(user.getPasswordHash()).isEqualTo("123");

        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void shouldChangePasswordSuccessfully() {
        User user = new User("A", "B", "ab@gmail.com", "oldPassword", Role.OPERATOR);
        ChangePasswordRequest request = new ChangePasswordRequest("oldPassword", "newPassword");

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())).thenReturn(true);
        when(passwordEncoder.encode(request.newPassword())).thenReturn("newPasswordHash");

        userService.changePassword(2L, request);

        assertThat(user.getPasswordHash()).isEqualTo("newPasswordHash");
    }


}
