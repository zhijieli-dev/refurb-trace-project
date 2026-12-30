package it.zhijieli.refurb_trace.security;

import it.zhijieli.refurb_trace.user.Role;
import it.zhijieli.refurb_trace.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class UserPrincipalTest {

    @Test
    void shouldMapUserToUserPrincipal() {
        User user = new User("Marco", "Verde", "marco@gmail.com", "123.com", Role.OPERATOR);

        ReflectionTestUtils.setField(user, "id", 1L);

        UserPrincipal userPrincipal = new UserPrincipal(user);

        assertThat(userPrincipal.getId()).isEqualTo(1L);
        assertThat(userPrincipal.getUsername()).isEqualTo("marco@gmail.com");
        assertThat(userPrincipal.getPassword()).isEqualTo("123.com");
        assertThat(userPrincipal.isEnabled()).isTrue();
    }

    @ParameterizedTest
    @CsvSource({
            "ADMIN, ROLE_ADMIN",
            "OPERATOR, ROLE_OPERATOR",
            "TECHNICIAN, ROLE_TECHNICIAN",

    })
    void shouldReturnCorrectAuthorities(Role role, String expectedAuthority) {
        User user = new User("Marco", "Verde", "marco@gmail.com", "123.com", role);
        UserPrincipal userPrincipal = new UserPrincipal(user);

        assertThat(userPrincipal.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly(expectedAuthority);
    }

    @Test
    void shouldBeDisabledWhenUserIsInactive() {
        User user = new User("Marco", "Verde", "marco@gmail.com", "123.com", Role.OPERATOR);
        user.deactivate();

        UserPrincipal userPrincipal = new UserPrincipal(user);

        assertThat(userPrincipal.isEnabled()).isFalse();
    }
}
