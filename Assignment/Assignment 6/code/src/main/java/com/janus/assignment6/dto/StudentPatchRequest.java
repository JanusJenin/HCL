package com.janus.assignment6.dto;
import jakarta.validation.constraints.*;
public record StudentPatchRequest(
 @Size(min=1,max=80) String name,
 @Email(message="Enter a valid email address") @Size(max=120) String email,
 @Size(min=1,max=60) String department,
 @Min(16) @Max(100) Integer age,
 @Pattern(regexp="^[0-9]{10,15}$", message="Phone number must contain 10 to 15 digits") String phoneNumber
) {}