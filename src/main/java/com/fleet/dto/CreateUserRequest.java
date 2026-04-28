package com.fleet.dto;
import com.fleet.enums.UserRole;
import jakarta.validation.constraints.*;
import lombok.*;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateUserRequest {
    @NotBlank @Size(min=3, max=50) private String username;
    @NotBlank @Email private String email;
    @NotBlank @Size(min=8) private String password;
    @NotBlank private String fullName;
    private String phone;
    @NotNull private UserRole role;
}
