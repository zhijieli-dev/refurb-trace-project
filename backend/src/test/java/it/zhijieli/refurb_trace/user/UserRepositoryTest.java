package it.zhijieli.refurb_trace.user;

import it.zhijieli.refurb_trace.config.JpaAuditingConfig;
import it.zhijieli.refurb_trace.user.dto.UserFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.domain.Specification;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@Testcontainers
@Import(JpaAuditingConfig.class)
class UserRepositoryTest {

    @Container
    @ServiceConnection
    private static final MySQLContainer mysql = new MySQLContainer("mysql:8.4");

    @Autowired
    private UserRepository userRepository;

    private User user;
    private User otherUser;

    @BeforeEach
    void setup() {
        String firstName = "Mario";
        String lastName = "Rossi";
        String email = "mario.rossi@example.com";
        String passwordHash = "hashedPassword";
        Role role = Role.OPERATOR;

        user = new User(firstName, lastName, email, passwordHash, role);

        firstName = "Luca";
        lastName = "Bianca";
        email = "luca@example.com";
        passwordHash = "123.com";
        role = Role.TECHNICIAN;
        otherUser = new User(firstName, lastName, email, passwordHash, role);
    }

    @Test
    void shouldSaveUser() {
        User savedUser =  userRepository.saveAndFlush(user);

        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getFirstName()).isEqualTo("Mario");
        assertThat(savedUser.getLastName()).isEqualTo("Rossi");
        assertThat(savedUser.getEmail()).isEqualTo("mario.rossi@example.com");
        assertThat(savedUser.getRole()).isEqualTo(Role.OPERATOR);
        assertThat(savedUser.isActive()).isTrue();
        assertThat(savedUser.getCreatedAt()).isNotNull();
        assertThat(savedUser.getUpdatedAt()).isNotNull();
    }

    @Test
    void shouldFindUserByEmail() {
        User savedUser = userRepository.saveAndFlush(user);
        Optional<User> foundUser = userRepository.findByEmail("mario.rossi@example.com");

        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getId()).isEqualTo(savedUser.getId());
        assertThat(foundUser.get().getEmail()).isEqualTo(savedUser.getEmail());
    }

    @Test
    void shouldReturnEmptyWhenEmailDoesNotExist() {
        Optional<User> foundUser = userRepository.findByEmail("mario.rossi@example.com");
        assertThat(foundUser).isEmpty();
    }

    @Test
    void shouldReturnTrueWhenEmailExists() {
        userRepository.saveAndFlush(user);
        boolean result = userRepository.existsByEmail("mario.rossi@example.com");
        assertThat(result).isTrue();
    }

    @Test
    void shouldReturnFalseWhenEmailDoesNotExist() {
        boolean result = userRepository.existsByEmail("mario.rossi@example.com");
        assertThat(result).isFalse();
    }

    @Test
    void shouldNotSaveUserWithDuplicateEmail() {
        userRepository.saveAndFlush(user);

        String firstName = "XXXX";
        String lastName = "YYYY";
        String email = "mario.rossi@example.com";
        String passwordHash = "hashedPassword";
        Role role = Role.TECHNICIAN;

        User newUser = new User(firstName, lastName, email, passwordHash, role);

        assertThatThrownBy(()-> userRepository.save(newUser))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    // Specification

    @Test
    void shouldFindUsersByFirstNameIgnoringCase() {
        userRepository.save(user);
        userRepository.save(otherUser);

        List<User> users = userRepository.findAll(UserSpecification.firstNameContains(" ARI "));

        assertThat(users.getFirst().getFirstName()).isEqualTo("Mario");
        assertThat(users).hasSize(1);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void shouldReturnAllUsersWhenFirstNameIsBlankOrNull(String searchFirstName) {
        userRepository.save(user);
        userRepository.save(otherUser);

        List<User> users = userRepository.findAll(UserSpecification.firstNameContains(searchFirstName));

        assertThat(users).extracting(User::getFirstName).containsExactlyInAnyOrder("Mario", "Luca");
    }

    @Test
    void shouldFindUsersByRole() {
        userRepository.save(user);
        userRepository.save(otherUser);

        List<User> users = userRepository.findAll(UserSpecification.hasRole(Role.TECHNICIAN));

        assertThat(users).extracting(User::getFirstName).containsExactly("Luca");
    }

    @Test
    void shouldReturnAllUsersWhenRoleIsNull() {
        userRepository.save(user);
        userRepository.save(otherUser);

        List<User> users = userRepository.findAll(UserSpecification.hasRole(null));

        assertThat(users).extracting(User::getFirstName).containsExactlyInAnyOrder("Mario", "Luca");
    }

    @Test
    void shouldFindOnlyActiveUsers() {
        otherUser.deactivate();

        userRepository.save(user);
        userRepository.save(otherUser);

        List<User> users = userRepository.findAll(UserSpecification.isActive(true));

        assertThat(users).extracting(User::getFirstName).containsExactly("Mario");
    }

    @Test
    void shouldFindOnlyInactiveUsers() {
        otherUser.deactivate();

        userRepository.save(user);
        userRepository.save(otherUser);

        List<User> users = userRepository.findAll(UserSpecification.isActive(false));

        assertThat(users).extracting(User::getFirstName).containsExactly("Luca");
    }

    @Test
    void shouldReturnAllUsersWhenActiveIsNull() {
        otherUser.deactivate();

        userRepository.save(user);
        userRepository.save(otherUser);

        List<User> users = userRepository.findAll(UserSpecification.isActive(null));

        assertThat(users).extracting(User::getFirstName).containsExactlyInAnyOrder("Luca", "Mario");
    }

    @Test
    void shouldFindActiveTechnicians() {
        otherUser.deactivate();

        String firstName = "Giulia";
        String lastName = "Verde";
        String email = "giulia@example.com";
        String passwordHash = "3333";
        Role role = Role.TECHNICIAN;
        User newUser = new User(firstName, lastName, email, passwordHash, role);

        userRepository.save(user);
        userRepository.save(otherUser);
        userRepository.save(newUser);

        UserFilter userFilter = new UserFilter(null, null, null, Role.TECHNICIAN, true);

        List<User> users = userRepository.findAll(UserSpecification.withFilters(userFilter));

        assertThat(users).extracting(User::getFirstName).containsExactly("Giulia");
    }

    @Test
    void shouldFindUsersByLastNameIgnoringCase() {
        userRepository.save(user);
        userRepository.save(otherUser);

        List<User> users = userRepository.findAll(UserSpecification.lastNameContains(" OSS "));

        assertThat(users).extracting(User::getFirstName).containsExactly("Mario");
    }

    @Test
    void shouldFindUsersByEmailIgnoringCase() {
        userRepository.save(user);
        userRepository.save(otherUser);

        List<User> users = userRepository.findAll(UserSpecification.emailContains(" LUC "));

        assertThat(users).extracting(User::getFirstName).containsExactly("Luca");
    }
}
