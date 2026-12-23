package com.devconnect.DevConnect.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class RegisterRequestDTO {

    @NotBlank(message = "Name is required and cannot be Blank!!!")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters.")
    private String name;

    @NotBlank(message = "Email is required and cannot be Blank!!!")
    @Email(message = "Email must be a valid email address!!!!")
    private String email;

    @NotBlank(message = "Password is required and cannot be Blank!!!!")
    @Size(min = 8, max = 72, message ="Password must be between 8 and 72 characters.")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]+$",
            message = "Password must contain at least one uppercase letter, one lowercase letter, " +
                    "one digit, and one special character (@$!%*?&)"
    )
    private String password;


}
