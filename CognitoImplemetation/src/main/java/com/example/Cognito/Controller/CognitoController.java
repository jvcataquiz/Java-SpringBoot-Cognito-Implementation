package com.example.Cognito.Controller;

import com.amazonaws.auth.ClasspathPropertiesFileCredentialsProvider;
import com.amazonaws.services.cognitoidp.AWSCognitoIdentityProvider;
import com.amazonaws.services.cognitoidp.AWSCognitoIdentityProviderClientBuilder;
import com.amazonaws.services.cognitoidp.model.*;
import com.example.Cognito.Dto.UserSignUpRequest;
import com.example.Cognito.Service.CognitoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/auth")
public class CognitoController {


    @Autowired
    private CognitoService cognitoService;
    @PostMapping("/signup")
    public UserType  signup(UserSignUpRequest signUpRequest) {

    return cognitoService.signup(signUpRequest);
        
    }


}
