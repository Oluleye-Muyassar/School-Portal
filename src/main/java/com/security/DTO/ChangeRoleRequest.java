package com.security.DTO;

import com.security.Model.Role;
import jakarta.validation.constraints.NotBlank;

public record ChangeRoleRequest(

        @NotBlank
        String role
) {
    public Role toRole (){
        return Role.valueOf(role.toUpperCase());
    }
}
