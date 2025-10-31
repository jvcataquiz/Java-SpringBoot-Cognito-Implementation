package com.example.Cognito.Service;

import com.amazonaws.auth.ClasspathPropertiesFileCredentialsProvider;
import com.amazonaws.services.cognitoidp.AWSCognitoIdentityProvider;
import com.amazonaws.services.cognitoidp.AWSCognitoIdentityProviderClientBuilder;
import com.amazonaws.services.cognitoidp.model.*;
import com.example.Cognito.Dto.UserSignUpRequest;
import com.example.Cognito.StartApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CognitoService {

    Logger log = LoggerFactory.getLogger(CognitoService.class);
    public UserType signup(UserSignUpRequest signUpRequest)
    {
        AWSCognitoIdentityProvider cognitoClient = getAmazonCognitoIdentityClient();
        log.info("cognitoClient {}", cognitoClient);
        AdminCreateUserRequest cognitoRequest = new AdminCreateUserRequest()
                .withUserPoolId("userpool")
                .withUsername(signUpRequest.getUsername())
                .withUserAttributes(
                        new AttributeType()
                                .withName("email")
                                .withValue(signUpRequest.getEmail()),
                        new AttributeType()
                                .withName("name")
                                .withValue(signUpRequest.getName()),
                        new AttributeType()
                                .withName("family_name")
                                .withValue(signUpRequest.getLastName()),
                        new AttributeType()
                                .withName("phone_number")
                                .withValue(signUpRequest.getPhoneNumber()),
                        new AttributeType()
                                .withName("custom:companyName")
                                .withValue(signUpRequest.getCompanyName()),
                        new AttributeType()
                                .withName("custom:companyPosition")
                                .withValue(signUpRequest.getCompanyPosition()),
                        new AttributeType()
                                .withName("email_verified")
                                .withValue("true"))
                .withTemporaryPassword("!temporaryPassword")
                .withMessageAction("SUPPRESS")
                .withDesiredDeliveryMediums(DeliveryMediumType.EMAIL)
                .withForceAliasCreation(Boolean.FALSE);
        log.info("cognitoRequest {}", cognitoRequest);
        AdminCreateUserResult createUserResult =  cognitoClient.adminCreateUser(cognitoRequest);
        UserType cognitoUser =  createUserResult.getUser();

        return cognitoUser;
    }

    public AWSCognitoIdentityProvider getAmazonCognitoIdentityClient() {
        ClasspathPropertiesFileCredentialsProvider propertiesFileCredentialsProvider =
                new ClasspathPropertiesFileCredentialsProvider();

        return AWSCognitoIdentityProviderClientBuilder.standard()
                .withCredentials(propertiesFileCredentialsProvider)
                .withRegion("us-east-1")
                .build();

    }
}
