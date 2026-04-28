package com.fleet.dto;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CreateDriverRequest {
    @NotBlank private String username;
    @NotBlank @Email private String email;
    @NotBlank private String password;
    @NotBlank private String fullName;
    private String phone;
    @NotBlank private String employeeId;
    @NotBlank private String licenseNumber;
    @NotNull @Future private LocalDate licenseExpiry;
    @NotBlank private String licenseClass;
    private LocalDate dateOfBirth;
    private String address;
    private String emergencyContact;
    private String emergencyPhone;
    private LocalDate hireDate;
    private String notes;
}
