package it.zhijieli.refurb_trace.security;

import it.zhijieli.refurb_trace.config.SecurityConfig;
import it.zhijieli.refurb_trace.user.Role;
import it.zhijieli.refurb_trace.user.User;
import it.zhijieli.refurb_trace.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.RequestBuilder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(useDefaultFilters = false)
@Import({SecurityConfig.class, CustomUserDetailsService.class})
public class LoginTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UserRepository userRepository;

    private User createUser(String email, String password) {
        return new User("XXX", "YYY", email, passwordEncoder.encode(password), Role.OPERATOR);
    }

    private RequestBuilder createLoginRequest(String email, String password) {
        return SecurityMockMvcRequestBuilders
                .formLogin("/api/auth/login")
                .user("email", email)
                .password(password);
    }

    @Test
    void shouldLoginSuccessfully() throws Exception {
        String email = "alfa@gmail.com";
        String password = "123.com";

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(createUser(email, password)));

        mockMvc.perform(createLoginRequest(email, password))
                .andExpect(status().isNoContent())
                .andExpect(authenticated().withUsername(email));
    }

    @Test
    void shouldReturnUnauthorizedWhenPasswordIsIncorrect() throws Exception {
        String email = "alfa@gmail.com";
        String password = "123.com";

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(createUser(email, password)));

        mockMvc.perform(createLoginRequest(email, "321.com"))
                .andExpect(status().isUnauthorized())
                .andExpect(unauthenticated());

        verify(userRepository).findByEmail(email);
    }

    @Test
    void shouldReturnUnauthorizedWhenEmailDoesNotExist() throws Exception {
        String email = "alfa@gmail.com";
        String password = "123.com";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        mockMvc.perform(createLoginRequest(email, password))
                .andExpect(status().isUnauthorized())
                .andExpect(unauthenticated());

        verify(userRepository).findByEmail(email);
    }

    @Test
    void shouldReturnUnauthorizedWhenUserIsInactive() throws Exception {
        String email = "alfa@gmail.com";
        String password = "123.com";

        User user = createUser(email, password);
        user.deactivate();

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        mockMvc.perform(createLoginRequest(email, password))
                .andExpect(status().isUnauthorized())
                .andExpect(unauthenticated());

        verify(userRepository).findByEmail(email);
    }

    @Test
    void shouldReturnForbiddenWhenCsrfTokenIsMissing() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .param("email", "alfa@gmail.com")
                        .param("password", "123"))
                .andExpect(status().isForbidden())
                .andExpect(unauthenticated());

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldReturnForbiddenWhenCsrfTokenIsInvalid() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .with(csrf().useInvalidToken())
                        .param("email", "alfa@gmail.com")
                        .param("password", "123"))
                .andExpect(status().isForbidden())
                .andExpect(unauthenticated());

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldRemainAuthenticatedAfterLogin() throws Exception {
        String email = "alfa@gmail.com";
        String password = "123.com";

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(createUser(email, password)));

        MvcResult result = mockMvc.perform(createLoginRequest(email, password))
                .andExpect(status().isNoContent())
                .andExpect(authenticated())
                .andReturn();

        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);

        assertNotNull(session);

        mockMvc.perform(get("/api/users")
                        .session(session))
                .andExpect(authenticated().withUsername(email))
                .andExpect(status().isForbidden());
    }
}
