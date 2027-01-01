package it.zhijieli.refurb_trace.user;

import it.zhijieli.refurb_trace.config.SecurityConfig;
import it.zhijieli.refurb_trace.security.UserPrincipal;
import it.zhijieli.refurb_trace.user.dto.ChangePasswordRequest;
import it.zhijieli.refurb_trace.user.dto.UserResponse;
import it.zhijieli.refurb_trace.user.exception.IncorrectCurrentPasswordException;
import it.zhijieli.refurb_trace.user.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProfileController.class)
@Import({SecurityConfig.class})
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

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

    @Test
    void shouldChangePasswordSuccessfully() throws Exception {
        UserPrincipal userPrincipal = createUserPrincipal(2L, Role.OPERATOR);
        ChangePasswordRequest request = new ChangePasswordRequest("oldPassword", "newPassword");

        mockMvc.perform(post("/api/me/password")
                        .with(csrf())
                        .with(user(userPrincipal))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());

        verify(userService).changePassword(2L, request);
    }

    @Test
    void shouldReturnBadRequestWhenCurrentPasswordIsIncorrect() throws Exception {
        UserPrincipal userPrincipal = createUserPrincipal(2L, Role.OPERATOR);
        ChangePasswordRequest request = new ChangePasswordRequest("wrongPassword", "newPassword");

        doThrow(new IncorrectCurrentPasswordException()).when(userService).changePassword(2L, request);

        mockMvc.perform(post("/api/me/password")
                        .with(user(userPrincipal))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.detail").value("Current password is incorrect"));
    }

    @Test
    void shouldReturnBadRequestWhenChangePasswordRequestIsInvalid() throws Exception {
        UserPrincipal userPrincipal = createUserPrincipal(2L, Role.OPERATOR);
        ChangePasswordRequest request = new ChangePasswordRequest("", "");

        mockMvc.perform(post("/api/me/password")
                        .with(user(userPrincipal))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Invalid Request"))
                .andExpect(jsonPath("$.errors.currentPassword").exists())
                .andExpect(jsonPath("$.errors.newPassword").exists());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturnUnauthorizedWhenChangingPasswordWithoutAuthentication() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest("123", "321");

        mockMvc.perform(post("/api/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(csrf()))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturnForbiddenWhenChangingPasswordWithoutCsrfToken() throws Exception {
        UserPrincipal userPrincipal = createUserPrincipal(2L, Role.OPERATOR);
        ChangePasswordRequest request = new ChangePasswordRequest("123", "321");

        mockMvc.perform(post("/api/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(user(userPrincipal)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturnNotFoundWhenChangingPasswordForNonExistingUser() throws Exception {
        UserPrincipal userPrincipal = createUserPrincipal(99L, Role.OPERATOR);
        ChangePasswordRequest request = new ChangePasswordRequest("oldPassword", "newPassword");

        doThrow(new UserNotFoundException(99L)).when(userService).changePassword(99L, request);

        mockMvc.perform(post("/api/me/password")
                        .with(csrf())
                        .with(user(userPrincipal))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("User with id 99 not found"));
    }
}
