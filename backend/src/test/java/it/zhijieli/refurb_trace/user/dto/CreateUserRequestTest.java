package it.zhijieli.refurb_trace.user.dto;

import it.zhijieli.refurb_trace.user.Role;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class CreateUserRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void shouldPassValidationWhenRequestIsValid() {
        CreateUserRequest createUserRequest = new CreateUserRequest(
                "Mario",
                "Rossi",
                "mario.rossi@example.com",
                "TestPassword123!",
                Role.OPERATOR
        );

        Set<ConstraintViolation<CreateUserRequest>> violations = validator.validate(createUserRequest);
        assertThat(violations).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void shouldFailValidationWhenFirstNameIsBlank(String firstName) {
        CreateUserRequest createUserRequest = new CreateUserRequest(
                firstName,
                "Rossi",
                "mario.rossi@example.com",
                "TestPassword123!",
                Role.OPERATOR
        );

        Set<ConstraintViolation<CreateUserRequest>> violations = validator.validate(createUserRequest);

        assertThat(violations).extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("firstName");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void shouldFailValidationWhenLastNameIsBlank(String lastName) {
        CreateUserRequest createUserRequest = new CreateUserRequest(
                "Mario",
                lastName,
                "mario.rossi@example.com",
                "TestPassword123!",
                Role.OPERATOR
        );

        Set<ConstraintViolation<CreateUserRequest>> violations = validator.validate(createUserRequest);

        assertThat(violations).extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("lastName");
    }

    private static Stream<Arguments> invalidNameProvider() {
        return Stream.of(
                Arguments.of("A".repeat(81), "Rossi", "firstName"),
                Arguments.of("Mario", "B".repeat(81), "lastName"));
    }

    @ParameterizedTest
    @MethodSource("invalidNameProvider")
    void shouldFailValidationWhenNameExceedsMaxLength(String firstName, String lastName, String expectedField) {
        CreateUserRequest createUserRequest = new CreateUserRequest(
                firstName,
                lastName,
                "mario.rossi@example.com",
                "TestPassword123!",
                Role.OPERATOR
        );

        Set<ConstraintViolation<CreateUserRequest>> violations = validator.validate(createUserRequest);

        assertThat(violations).extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly(expectedField);
    }

    @Test
    void shouldFailValidationWhenEmailIsInvalid() {
        CreateUserRequest createUserRequest = new CreateUserRequest(
                "Mario",
                "Rossi",
                "invalid-email",
                "TestPassword123!",
                Role.OPERATOR
        );

        Set<ConstraintViolation<CreateUserRequest>> violations = validator.validate(createUserRequest);

        assertThat(violations).extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("email");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void shouldFailValidationWhenPasswordIsBlank(String password) {
        CreateUserRequest createUserRequest = new CreateUserRequest(
                "Mario",
                "Rossi",
                "mario.rossi@example.com",
                password,
                Role.OPERATOR
        );

        Set<ConstraintViolation<CreateUserRequest>> violations = validator.validate(createUserRequest);

        assertThat(violations).extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("password");
    }

    @Test
    void shouldFailValidationWhenRoleIsNull() {
        CreateUserRequest createUserRequest = new CreateUserRequest(
                "Mario",
                "Rossi",
                "mario.rossi@example.com",
                "TestPassword123!",
                null
        );

        Set<ConstraintViolation<CreateUserRequest>> violations = validator.validate(createUserRequest);

        assertThat(violations).extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("role");
    }

    @Test
    void shouldPassValidationWhenNamesHaveMaxLength() {
        CreateUserRequest createUserRequest = new CreateUserRequest(
                "A".repeat(80),
                "B".repeat(80),
                "mario.rossi@example.com",
                "TestPassword123!",
                Role.OPERATOR
        );

        Set<ConstraintViolation<CreateUserRequest>> violations = validator.validate(createUserRequest);
        assertThat(violations).isEmpty();
    }
}
