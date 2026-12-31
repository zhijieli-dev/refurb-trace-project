package it.zhijieli.refurb_trace.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth ->
                        auth
                                .requestMatchers("/api/users/**").hasRole("ADMIN")
                                .anyRequest().authenticated()
                )
                .exceptionHandling(ex ->
                        ex
                                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .formLogin(form ->
                        form
                                .loginProcessingUrl("/api/auth/login")
                                .usernameParameter("email")
                                .passwordParameter("password")
                                .successHandler((request, response, authentication)
                                        -> response.setStatus(HttpStatus.NO_CONTENT.value()))
                                .failureHandler((request, response, exception)
                                        -> response.setStatus(HttpStatus.UNAUTHORIZED.value()))
                )
                .logout(out ->
                        out
                                .logoutUrl("/api/auth/logout")
                                .logoutSuccessHandler((request, response, authentication)
                                                -> response.setStatus(HttpStatus.NO_CONTENT.value()))
                );

        return http.build();
    }
}
