package it.zhijieli.refurb_trace.user;

import it.zhijieli.refurb_trace.config.InitialAdminProperties;
import it.zhijieli.refurb_trace.user.dto.CreateUserRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InitialAdminRunnerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @Mock
    private Validator validator;

    @Mock
    private ConstraintViolation<CreateUserRequest> violation;

    private InitialAdminProperties initialAdminProperties;
    private InitialAdminRunner initialAdminRunner;

    @Captor
    private ArgumentCaptor<CreateUserRequest> requestArgumentCaptor;

    @BeforeEach
    void setUp() {
        initialAdminProperties = new InitialAdminProperties("Mario", "Rosso", "admin@gmail.com", "123");
        initialAdminRunner = new InitialAdminRunner(userService, userRepository, initialAdminProperties, validator);
    }

    @Test
    void shouldNotCreateAdminWhenUsersAlreadyExist() throws Exception {
        when(userRepository.count()).thenReturn(1L);

        initialAdminRunner.run(new DefaultApplicationArguments());

        verifyNoInteractions(userService, validator);
    }

    @Test
    void shouldThrowExceptionWhenInitialAdminConfigurationIsInvalid() {
        when(userRepository.count()).thenReturn(0L);

        when(validator.validate(any(CreateUserRequest.class))).thenReturn(Set.of(violation));

        assertThatThrownBy(() -> initialAdminRunner.run(new DefaultApplicationArguments()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Invalid initial admin configuration");

        verifyNoInteractions(userService);
    }

    @Test
    void shouldCreateAdminWhenNoUsersExist() throws Exception {
        when(userRepository.count()).thenReturn(0L);
        when(validator.validate(any(CreateUserRequest.class))).thenReturn(Set.of());

        initialAdminRunner.run(new DefaultApplicationArguments());

        verify(userService).createUser(requestArgumentCaptor.capture());

        CreateUserRequest capturedRequest = requestArgumentCaptor.getValue();

        assertThat(capturedRequest.firstName()).isEqualTo(initialAdminProperties.firstName());
        assertThat(capturedRequest.lastName()).isEqualTo(initialAdminProperties.lastName());
        assertThat(capturedRequest.email()).isEqualTo(initialAdminProperties.email());
        assertThat(capturedRequest.password()).isEqualTo(initialAdminProperties.password());
        assertThat(capturedRequest.role()).isEqualTo(Role.ADMIN);
    }


}
