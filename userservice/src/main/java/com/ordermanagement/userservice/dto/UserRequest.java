package com.ordermanagement.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest (

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name should not be exceeding 100 Charters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "please provide valid email Address")
        @Size(max = 150, message = "Email cannot exceed more than 150 Charters")
        String email,

        @Size(max = 20 , message = "Phone number cannot exceed more than 20")
        String phone
){
}
