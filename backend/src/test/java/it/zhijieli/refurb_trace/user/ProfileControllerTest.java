package it.zhijieli.refurb_trace.user;

import it.zhijieli.refurb_trace.config.SecurityConfig;
import it.zhijieli.refurb_trace.security.UserPrincipal;
import it.zhijieli.refurb_trace.user.dto.UserResponse;
import it.zhijieli.refurb_trace.user.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProfileController.class)
@Import({SecurityConfig.class})
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    private UserPrincipal createUserPrincipal(Long id, Role role) {
        User user = new User("AAA", "BBB", "ab@gmail.com", "123", role);
        ReflectionTestUtils.setField(user, "id", id);
        return new UserPrincipal(user);
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    void shouldReturnMyProfileForAnyRole(Role role) throws Exception {
        UserPrincipal userPrincipal = createUserPrincipal(2L, role);

        UserResponse response = new UserResponse(2L, "AAA", "BBB", "ab@gmail.com", role, true, LocalDateTime.now(), LocalDateTime.now());

        when(userService.getUserById(2L)).thenReturn(response);

        mockMvc.perform(get("/api/me")
                        .with(user(userPrincipal)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2L))
                .andExpect(jsonPath("$.firstName").value("AAA"))
                .andExpect(jsonPath("$.lastName").value("BBB"))
                .andExpect(jsonPath("$.email").value("ab@gmail.com"))
                .andExpect(jsonPath("$.role").value(role.name()));
    }

    @Test
    void shouldReturnUnauthorizedWhenUserIsNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturnNotFoundWhenAuthenticatedUserDoesNotExist() throws Exception {
        UserPrincipal userPrincipal = createUserPrincipal(99L, Role.OPERATOR);

        when(userService.getUserById(99L)).thenThrow(new UserNotFoundException(99L));

        mockMvc.perform(get("/api/me")
                        .with(user(userPrincipal)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("User with id 99 not found"));
    }
}
