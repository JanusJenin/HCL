package com.janus.assignment6.dto;
import jakarta.validation.constraints.*;
public record StudentRequest(
 @NotBlank(message="Name is required") @Size(max=80) String name,
 @NotBlank(message="Email is required") @Email(message="Enter a valid email address") @Size(max=120) String email,
 @NotBlank(message="Department is required") @Size(max=60) String department,
 @NotNull(message="Age is required") @Min(value=16) @Max(value=100) Integer age,
 @NotBlank(message="Phone number is required") @Pattern(regexp="^[0-9]{10,15}$", message="Phone number must contain 10 to 15 digits") String phoneNumber
) {}