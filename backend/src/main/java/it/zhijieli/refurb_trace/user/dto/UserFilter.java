package it.zhijieli.refurb_trace.user.dto;

import it.zhijieli.refurb_trace.user.Role;

public record UserFilter(
        String firstName,
        String lastName,
        String email,
        Role role,
        Boolean active
) {
}
