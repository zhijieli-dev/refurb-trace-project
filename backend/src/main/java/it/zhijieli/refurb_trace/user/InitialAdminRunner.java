package it.zhijieli.refurb_trace.user;

import it.zhijieli.refurb_trace.config.InitialAdminProperties;
import it.zhijieli.refurb_trace.user.dto.CreateUserRequest;
import jakarta.validation.ConstraintViolation;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import jakarta.validation.Validator;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class InitialAdminRunner implements ApplicationRunner {
    private final UserService userService;
    private final UserRepository userRepository;
    private final InitialAdminProperties initialAdminProperties;
    private final Validator validator;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if(userRepository.count() > 0) {
            return;
        }

        CreateUserRequest request = new CreateUserRequest(
                initialAdminProperties.firstName(),
                initialAdminProperties.lastName(),
                initialAdminProperties.email(),
                initialAdminProperties.password(),
                Role.ADMIN
        );

        Set<ConstraintViolation<CreateUserRequest>> violations = validator.validate(request);
        if(!violations.isEmpty()) {
            throw new IllegalStateException("Invalid initial admin configuration");
        }

        userService.createUser(request);
    }
}
