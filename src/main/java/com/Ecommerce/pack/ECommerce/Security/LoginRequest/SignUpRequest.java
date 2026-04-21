package com.Ecommerce.pack.ECommerce.Security.LoginRequest;

import com.Ecommerce.pack.ECommerce.Model.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

@Data
public class SignUpRequest {
    @NotBlank
    @Size(min = 3, max=20)
    private String username;

    @NotBlank
    @Size(min = 7, max=20)
    private String email;

    private Set<String> roles;

    @NotBlank
    @Size(min = 8, max=40)
    private String password;
}
