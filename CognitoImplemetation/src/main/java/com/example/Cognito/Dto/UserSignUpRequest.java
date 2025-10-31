package com.example.Cognito.Dto;

import lombok.Data;

@Data
public class UserSignUpRequest {
   private String username;
    private String name;
    private String email;
    private String lastName;
    private String phoneNumber;
    private String companyName;

    private String companyPosition;
}
