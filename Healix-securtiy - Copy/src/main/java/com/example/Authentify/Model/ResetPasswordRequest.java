package com.example.Authentify.Model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResetPasswordRequest {

    @NotBlank(message = "New Password is needed")
    @Size(min = 6,message = "More than 6 Characters needed.")
    private String newPassword;
    @NotBlank(message = "OTP is needed")
    private String otp;
    @NotBlank(message = "Email is needed")
    private String email;
}
