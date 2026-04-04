package com.dung.event_workshop.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistrationFormDto {

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Professional title is required")
    private String professionalTitle;

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    // Track người dùng chọn
    private String track; // "TECHNICAL" hoặc "MANAGEMENT"
}