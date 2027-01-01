package org.mohit.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(

   @NotBlank(message = "name is required")
   @Size(max = 100, message = "name cannot exceed 100 characters")
   String name,

   @NotBlank(message = "email is required")
   @Email(message = "email should be valid")
   @Size(max = 100, message = "email cannot exceed 100 characters")
   String email,

   @Size(max = 20, message = "phone number cannot exceed 20 characters")
   String phone
) {}