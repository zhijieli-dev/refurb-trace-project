package it.zhijieli.refurb_trace.user;

import it.zhijieli.refurb_trace.user.dto.UserResponse;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UserMapperTest {

    private final UserMapper userMapper = new UserMapper();

    @Test
    void shouldMapUserToUserResponse() {
        String firstName = "Mario";
        String lastName = "Rossi";
        String email = "mario.rossi@example.com";
        String passwordHash = "hashedPassword";
        Role role = Role.OPERATOR;

        User user = new User(firstName, lastName, email, passwordHash, role);

        UserResponse userResponse = userMapper.toResponse(user);

        assertThat(userResponse.id()).isNull();
        assertThat(userResponse.createdAt()).isNull();
        assertThat(userResponse.updatedAt()).isNull();

        assertThat(userResponse.firstName()).isEqualTo(user.getFirstName());
        assertThat(userResponse.lastName()).isEqualTo(user.getLastName());
        assertThat(userResponse.email()).isEqualTo(user.getEmail());
        assertThat(userResponse.role()).isEqualTo(user.getRole());
        assertThat(userResponse.active()).isEqualTo(user.isActive());
    }


}
