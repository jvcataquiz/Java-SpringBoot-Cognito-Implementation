package com.example.Cognito;

import com.amazonaws.auth.ClasspathPropertiesFileCredentialsProvider;
import com.amazonaws.services.cognitoidp.AWSCognitoIdentityProvider;
import com.amazonaws.services.cognitoidp.AWSCognitoIdentityProviderClientBuilder;
import com.amazonaws.services.cognitoidp.model.*;
import com.example.Cognito.Dto.AuthenticationRequest;
import com.example.Cognito.Dto.AuthenticationResponse;
import com.example.Cognito.Dto.UserResponse;
import com.example.Cognito.Dto.UserSignUpRequest;
import com.example.Cognito.Service.CognitoService;
import com.example.Cognito.Util.Constants;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.RemoteJWKSet;
import com.nimbusds.jose.proc.JWSKeySelector;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.client.RestTemplate;
import org.springframework.security.core.Authentication;
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.nimbusds.jose.JWSAlgorithm.RS256;

@SpringBootApplication
public class StartApplication {
    static Logger log = LoggerFactory.getLogger(StartApplication.class);



    public static void main(String[] args) throws ParseException, JOSEException {
        SpringApplication.run(StartApplication.class, args);
        UserSignUpRequest userSignUpRequest = new UserSignUpRequest();

//        userSignUpRequest.setName("Try");
//        userSignUpRequest.setCompanyName("try");
//        userSignUpRequest.setUsername("try");
//        userSignUpRequest.setLastName("try");
//        userSignUpRequest.setCompanyPosition("try");
//        userSignUpRequest.setPhoneNumber("try");
//
//        UserType data = signup(userSignUpRequest);
//
//        log.info("data {}", data);

        AuthenticationRequest data = new AuthenticationRequest();
        data.setUsername("try@gmail.com");
        data.setPassword("");
        ResponseEntity<AuthenticationResponse> authenticationResponseResponseEntity = authenticationRequest(data);
        log.info("authenticationResponseResponseEntity {}", authenticationResponseResponseEntity);
    }


    public static ResponseEntity<AuthenticationResponse> authenticationRequest(AuthenticationRequest authenticationRequest){

        String expiresIn = null;
        String token = null;
        String accessToken = null;
        String username = authenticationRequest.getUsername();
        String password = authenticationRequest.getPassword();
        String newPassword = authenticationRequest.getNewPassword();
        AuthenticationResponse authenticationResponse = null;


        Map<String, String> credentials = new HashMap<>();
        credentials.put(Constants.PASS_WORD_KEY, password);
        credentials.put(Constants.NEW_PASS_WORD_KEY, newPassword);

        // throws authenticationException if it fails !

        AuthenticationManager authenticationManager = null;
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, credentials));


        Map<String,String> authenticatedCredentials = (Map<String, String>) authentication.getCredentials();
        token = authenticatedCredentials.get(Constants.ID_TOKEN_KEY);
        expiresIn = authenticatedCredentials.get(Constants.EXPIRES_IN_KEY);
        accessToken = authenticatedCredentials.get(Constants.ACCESS_TOKEN_KEY);

        UserResponse userResponse = getUserInfo(accessToken);

        SecurityContextHolder.getContext().setAuthentication(authentication);

        authenticationResponse = new AuthenticationResponse(token, expiresIn, accessToken, userResponse);
        authenticationResponse.setAccessToken(token);
        authenticationResponse.setExpiresIn(expiresIn);
        authenticationResponse.setSessionToken(accessToken);
        authenticationResponse.setUserData(userResponse);


        // Return the token
        return ResponseEntity.ok(new AuthenticationResponse(token, expiresIn, accessToken, userResponse));

    }

    public static UserResponse getUserInfo(String accessToken) {
        AWSCognitoIdentityProvider cognitoClient = getAmazonCognitoIdentityClient();

        try {

            if (accessToken == null || accessToken== "" ){
                log.info("User must provide an access token User must provide an access token");
            }
            GetUserRequest userRequest = new GetUserRequest()
                    .withAccessToken(accessToken);
            GetUserResult userResult = cognitoClient.getUser(userRequest);
            List<AttributeType> userAttributes = userResult.getUserAttributes();
            UserResponse userResponse = getUserAttributesData(userAttributes, userResult.getUsername());
            return userResponse;

        }catch (com.amazonaws.services.cognitoidp.model.AWSCognitoIdentityProviderException e){
            log.info(e.getMessage(), e.getErrorCode(), e.getMessage() + e.getErrorCode());
            throw e;
        }catch(Exception e) {
            log.info(e.getMessage());
            throw e;
        }

    }

    private static UserResponse getUserAttributesData(List<AttributeType> userAttributes, String username) {
        UserResponse userResponse = new UserResponse();

        userResponse.setUsername(username);

        for(AttributeType attribute : userAttributes) {
            if(attribute.getName().equals("email")) {
                userResponse.setEmail(attribute.getValue());
            }else if(attribute.getName().equals("phone_number")) {
                userResponse.setPhoneNumber(attribute.getValue());
            }else if(attribute.getName().equals("name")) {
                userResponse.setName(attribute.getValue());
            }else if(attribute.getName().equals("family_name")) {
                userResponse.setLastname(attribute.getValue());
            }else if(attribute.getName().equals("custom:companyPosition")) {
                userResponse.setCompanyPosition(attribute.getValue());
            }
        }

        return userResponse;
    }


    public static UserType signup(UserSignUpRequest signUpRequest)
    {
        AWSCognitoIdentityProvider cognitoClient = getAmazonCognitoIdentityClient();
        log.info("cognitoClient {}", cognitoClient);
        AdminCreateUserRequest cognitoRequest = new AdminCreateUserRequest()
                .withUserPoolId("us-east-1_Qqtfujski")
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

    public static AWSCognitoIdentityProvider getAmazonCognitoIdentityClient() {
        ClasspathPropertiesFileCredentialsProvider propertiesFileCredentialsProvider =
                new ClasspathPropertiesFileCredentialsProvider();

        return AWSCognitoIdentityProviderClientBuilder.standard()
                .withCredentials(propertiesFileCredentialsProvider)
                .withRegion("us-east-1")
                .build();

    }
}
