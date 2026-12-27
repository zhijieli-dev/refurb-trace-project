package it.zhijieli.refurb_trace.user.dto;

import it.zhijieli.refurb_trace.user.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank @Size(max = 80) String firstName,
        @NotBlank @Size(max = 80) String lastName,
        @NotBlank @Size(max = 255) @Email String email,
        @NotBlank String password,
        @NotNull Role role
) {
}
