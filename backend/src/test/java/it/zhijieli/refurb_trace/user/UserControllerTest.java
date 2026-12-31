package it.zhijieli.refurb_trace.user;

import it.zhijieli.refurb_trace.config.SecurityConfig;
import it.zhijieli.refurb_trace.security.UserPrincipal;
import it.zhijieli.refurb_trace.user.dto.CreateUserRequest;
import it.zhijieli.refurb_trace.user.dto.UpdateUserRequest;
import it.zhijieli.refurb_trace.user.dto.UserFilter;
import it.zhijieli.refurb_trace.user.dto.UserResponse;
import it.zhijieli.refurb_trace.user.exception.EmailAlreadyExistsException;
import it.zhijieli.refurb_trace.user.exception.SelfDeactivationException;
import it.zhijieli.refurb_trace.user.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    private UserPrincipal createAdminPrincipal(Long id) {
        User user = new User("admin", "ad", "admin@gmail.com", "123", Role.ADMIN);
        ReflectionTestUtils.setField(user, "id", id);
        return new UserPrincipal(user);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnUserWhenIdExists() throws Exception {
        UserResponse userResponse = new UserResponse(
                1L,
                "Marco",
                "Rossi",
                "marco@gmail.com",
                Role.ADMIN,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(userService.getUserById(1L)).thenReturn(userResponse);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Marco"))
                .andExpect(jsonPath("$.lastName").value("Rossi"))
                .andExpect(jsonPath("$.email").value("marco@gmail.com"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        when(userService.getUserById(99L)).thenThrow(new UserNotFoundException(99L));

        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("User with id 99 not found"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnFilteredPageOfUsers() throws Exception {
        UserResponse userResponse = new UserResponse(
                1L,
                "Marco",
                "Rossi",
                "marco@gmail.com",
                Role.TECHNICIAN,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        PageRequest pageRequest = PageRequest.of(0, 10);

        UserFilter userFilter = new UserFilter(null, null, null, Role.TECHNICIAN, true);

        Page<UserResponse> page = new PageImpl<>(List.of(userResponse), pageRequest, 1);

        when(userService.getUsers(pageRequest, userFilter)).thenReturn(page);

        mockMvc.perform(get("/api/users")
                        .param("role", "TECHNICIAN")
                        .param("active", "true")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].firstName").value("Marco"))
                .andExpect(jsonPath("$.content[0].role").value("TECHNICIAN"))
                .andExpect(jsonPath("$.content[0].active").value(true))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.size").value(10))
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.page.totalPages").value(1));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnEmptyPageWhenNoUsersMatchFilters() throws Exception {
        PageRequest pageRequest = PageRequest.of(0, 10);
        UserFilter userFilter = new UserFilter(null, null, null, Role.TECHNICIAN, false);
        Page<UserResponse> page = Page.empty(pageRequest);

        when(userService.getUsers(pageRequest, userFilter)).thenReturn(page);

        mockMvc.perform(get("/api/users")
                        .param("page", "0")
                        .param("size", "10")
                        .param("role", "TECHNICIAN")
                        .param("active", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.size").value(10))
                .andExpect(jsonPath("$.page.totalElements").value(0))
                .andExpect(jsonPath("$.page.totalPages").value(0));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldCreateUserSuccessfully() throws Exception {
        CreateUserRequest request = new CreateUserRequest(
                "Beta",
                "XD",
                "beta@gmail.com",
                "123.com",
                Role.OPERATOR
        );

        UserResponse response = new UserResponse(
                1L,
                "Beta",
                "XD",
                "beta@gmail.com",
                Role.OPERATOR,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(userService.createUser(request)).thenReturn(response);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(header().string("Location", "/api/users/1"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnBadRequestWhenEmailIsInvalid() throws Exception {
        CreateUserRequest request = new CreateUserRequest(
                "Beta",
                "XD",
                "betagmailcom",
                "123.com",
                Role.OPERATOR
        );

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Invalid Request"))
                .andExpect(jsonPath("$.errors.email").isNotEmpty());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnConflictWhenEmailAlreadyExists() throws Exception {
        CreateUserRequest request = new CreateUserRequest(
                "Beta",
                "XD",
                "beta@gmail.com",
                "123.com",
                Role.OPERATOR
        );

        when(userService.createUser(request)).thenThrow(new EmailAlreadyExistsException());

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Conflict"))
                .andExpect(jsonPath("$.detail").value("Email is already registered"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldUpdateUserSuccessfully() throws Exception {
        UpdateUserRequest request = new UpdateUserRequest("Alfa", "XXX", "alfa@gmail.com", Role.OPERATOR);
        UserResponse response = new UserResponse(
                1L,
                "Alfa",
                "XXX",
                "alfa@gmail.com",
                Role.OPERATOR,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(userService.updateUser(1L, request)).thenReturn(response);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(csrf())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(response.id()))
                .andExpect(jsonPath("$.firstName").value(response.firstName()))
                .andExpect(jsonPath("$.lastName").value(response.lastName()))
                .andExpect(jsonPath("$.email").value(response.email()))
                .andExpect(jsonPath("$.role").value(response.role().name()));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnNotFoundWhenUpdatingNonExistingUser() throws Exception {
        UpdateUserRequest request = new UpdateUserRequest("Alfa", "XXX", "alfa@gmail.com", Role.OPERATOR);

        when(userService.updateUser(99L, request)).thenThrow(new UserNotFoundException(99L));

        mockMvc.perform(put("/api/users/99")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("User with id 99 not found"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnConflictWhenUpdatingUserWithExistingEmail() throws Exception {
        UpdateUserRequest request = new UpdateUserRequest("Alfa", "XXX", "alfa@gmail.com", Role.OPERATOR);

        when(userService.updateUser(1L, request)).thenThrow(new EmailAlreadyExistsException());

        mockMvc.perform(put("/api/users/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Conflict"))
                .andExpect(jsonPath("$.detail").value("Email is already registered"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnBadRequestWhenUpdatingUserWithInvalidData() throws Exception {
        UpdateUserRequest request = new UpdateUserRequest("", "Rossi", "invalid-email", null);

        mockMvc.perform(put("/api/users/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Invalid Request"))
                .andExpect(jsonPath("$.errors.firstName").isNotEmpty())
                .andExpect(jsonPath("$.errors.email").isNotEmpty())
                .andExpect(jsonPath("$.errors.role").isNotEmpty());

        verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldActivateUserSuccessfully() throws Exception {
        UserResponse response = new UserResponse(
                2L,
                "Marco",
                "Rossi",
                "marco@gmail.com",
                Role.OPERATOR,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(userService.activateUser(2L)).thenReturn(response);

        mockMvc.perform(patch("/api/users/2/activate")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.id").value(2));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnNotFoundWhenActivatingNonExistingUser() throws Exception {
        when(userService.activateUser(99L)).thenThrow(new UserNotFoundException(99L));

        mockMvc.perform(patch("/api/users/99/activate")
                        .with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("User with id 99 not found"));
    }

    @Test
    void shouldDeactivateUserSuccessfully() throws Exception {
        UserPrincipal userPrincipal = createAdminPrincipal(1L);

        UserResponse response = new UserResponse(
                2L,
                "Beta",
                "Verde",
                "beta@gmail.com",
                Role.OPERATOR,
                false,
                null,
                null
        );

        when(userService.deactivateUser(2L, 1L)).thenReturn(response);

        mockMvc.perform(patch("/api/users/2/deactivate")
                        .with(user(userPrincipal))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void shouldReturnForbiddenWhenDeactivatingOwnAccount() throws Exception {
        UserPrincipal userPrincipal = createAdminPrincipal(1L);

        when(userService.deactivateUser(1L, 1L))
                .thenThrow(new SelfDeactivationException());

        mockMvc.perform(patch("/api/users/1/deactivate")
                        .with(user(userPrincipal))
                        .with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Forbidden"))
                .andExpect(jsonPath("$.detail").value("You cannot deactivate your own account"));
    }

    @Test
    void shouldReturnNotFoundWhenDeactivatingNonExistingUser() throws Exception {
        UserPrincipal userPrincipal = createAdminPrincipal(1L);

        when(userService.deactivateUser(99L, 1L))
                .thenThrow(new UserNotFoundException(99L));

        mockMvc.perform(patch("/api/users/99/deactivate")
                        .with(csrf())
                        .with(user(userPrincipal)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Not Found"))
                .andExpect(jsonPath("$.detail").value("User with id 99 not found"));

    }

    @ParameterizedTest
    @ValueSource(strings = {"OPERATOR", "TECHNICIAN"})
    void shouldReturnForbiddenWhenNonAdminActivatesUser(String role) throws Exception {
        mockMvc.perform(patch("/api/users/2/activate")
                        .with(user("test").roles(role))
                        .with(csrf()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnForbiddenWhenCsrfTokenIsMissing() throws Exception {
        mockMvc.perform(patch("/api/users/2/activate"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturnForbiddenWhenCsrfTokenIsInvalid() throws Exception {
        mockMvc.perform(patch("/api/users/2/activate")
                        .with(csrf().useInvalidToken()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturnUnauthorizedWhenUserIsNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/users/2"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userService);
    }
}
