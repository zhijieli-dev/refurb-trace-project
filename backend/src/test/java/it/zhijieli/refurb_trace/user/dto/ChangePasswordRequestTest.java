package it.zhijieli.refurb_trace.user.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ChangePasswordRequestTest {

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
        ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest(
                "123.com",
                "321.com"
        );

        Set<ConstraintViolation<ChangePasswordRequest>> violations = validator.validate(changePasswordRequest);

        assertThat(violations).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void shouldFailValidationWhenCurrentPasswordIsBlank(String currentPassword) {
        ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest(
                currentPassword,
                "321.com"
        );

        Set<ConstraintViolation<ChangePasswordRequest>> violations = validator.validate(changePasswordRequest);

        assertThat(violations).extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("currentPassword");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void shouldFailValidationWhenNewPasswordIsBlank(String newPassword) {
        ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest(
                "123.com",
                newPassword
        );

        Set<ConstraintViolation<ChangePasswordRequest>> violations = validator.validate(changePasswordRequest);

        assertThat(violations).extracting(violation -> violation.getPropertyPath().toString())
                .containsExactly("newPassword");
    }
}
