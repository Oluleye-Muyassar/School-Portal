package com.security.DTO;

import com.security.Model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;

/**
 * DTO for {@link com.security.Model.User}
 */
public record RegisterRequest(

        @NotBlank(message = "First name is required")
        String firstName,
        @NotBlank(message = "Last name is required")
        String lastName,
        @NotBlank(message = "email is required")
        @Email(message = "email must be valid")
        String email,

        @NotBlank(message = "password is required")
        @jakarta.validation.constraints.Size(min = 6, message = "password must be at least 8 characters")
        String password,

        @NotBlank(message = "role is required")
        String role
    ) implements Serializable {

    public Role toRole () {
        return Role.valueOf(role.toUpperCase());
    }
}