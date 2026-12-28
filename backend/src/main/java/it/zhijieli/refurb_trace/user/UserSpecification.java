package it.zhijieli.refurb_trace.user;

import it.zhijieli.refurb_trace.user.dto.UserFilter;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecification {

    private static Specification<User> containsIgnoreCase(String field, String value) {
        if (value == null || value.isBlank()) {
            return Specification.unrestricted();
        }

        return ((root, query, criteriaBuilder)
                -> criteriaBuilder.like(criteriaBuilder.lower(root.get(field)), "%" + value.trim().toLowerCase() + "%"));
    }

    public static Specification<User> hasRole(Role role) {
        if (role == null) {
            return Specification.unrestricted();
        }

        return ((root, query, criteriaBuilder)
                -> criteriaBuilder.equal(root.get("role"), role));
    }

    public static Specification<User> isActive(Boolean active) {
        if (active == null) {
            return Specification.unrestricted();
        }

        return ((root, query, criteriaBuilder)
                -> criteriaBuilder.equal(root.get("active"), active));
    }

    public static Specification<User> firstNameContains(String firstName) {
        return containsIgnoreCase("firstName", firstName);
    }

    public static Specification<User> lastNameContains(String lastName) {
        return containsIgnoreCase("lastName", lastName);
    }

    public static Specification<User> emailContains(String email) {
        return containsIgnoreCase("email", email);
    }

    public static Specification<User> withFilters(UserFilter filter) {
        return UserSpecification
                .hasRole(filter.role())
                .and(isActive(filter.active()))
                .and(firstNameContains(filter.firstName()))
                .and(lastNameContains(filter.lastName()))
                .and(emailContains(filter.email()));
    }
}
