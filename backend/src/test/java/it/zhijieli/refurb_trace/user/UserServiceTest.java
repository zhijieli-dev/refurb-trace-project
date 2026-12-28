package it.zhijieli.refurb_trace.user;

import it.zhijieli.refurb_trace.user.dto.CreateUserRequest;
import it.zhijieli.refurb_trace.user.dto.UserResponse;
import it.zhijieli.refurb_trace.user.exception.EmailAlreadyExistsException;
import it.zhijieli.refurb_trace.user.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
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
}
