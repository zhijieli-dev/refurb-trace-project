package it.zhijieli.refurb_trace.user;

import it.zhijieli.refurb_trace.user.dto.*;
import it.zhijieli.refurb_trace.user.exception.EmailAlreadyExistsException;
import it.zhijieli.refurb_trace.user.exception.IncorrectCurrentPasswordException;
import it.zhijieli.refurb_trace.user.exception.SelfDeactivationException;
import it.zhijieli.refurb_trace.user.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest createUserRequest) {
        if(userRepository.existsByEmail(createUserRequest.email())) {
            throw new EmailAlreadyExistsException();
        }

        String passwordHash = passwordEncoder.encode(createUserRequest.password());

        User user = new User(
                createUserRequest.firstName(),
                createUserRequest.lastName(),
                createUserRequest.email(),
                passwordHash,
                createUserRequest.role()
        );

        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getUsers(Pageable pageable, UserFilter filter) {
        Specification<User> specification = UserSpecification.withFilters(filter);
        Page<User> users = userRepository.findAll(specification, pageable);
        return users.map(userMapper::toResponse);
    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        if(userRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new EmailAlreadyExistsException();
        }
        user.update(request.firstName(), request.lastName(), request.email(), request.role());
        userRepository.flush();
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse deactivateUser(Long id, Long authenticatedUserId) {
        if(id.equals(authenticatedUserId)) {
            throw new SelfDeactivationException();
        }

        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        user.deactivate();
        userRepository.flush();

        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse activateUser(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        user.activate();
        userRepository.flush();
        return userMapper.toResponse(user);
    }

    @Transactional
    public void changePassword(Long id, ChangePasswordRequest request) {
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        if(!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new IncorrectCurrentPasswordException();
        }
        user.changePassword(passwordEncoder.encode(request.newPassword()));
    }
}
