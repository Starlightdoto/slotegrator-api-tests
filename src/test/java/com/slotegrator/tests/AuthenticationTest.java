package com.slotegrator.tests;

import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

import com.slotegrator.models.LoginRequest;


public class AuthenticationTest extends BaseTest {

    @Test
    public void testGetUserToken() {
        
        LoginRequest credentials = new LoginRequest("langwacc@gmail.com", "Lc2fPKKb4BAx");

        Response response = given()
                .body(credentials)  
                .when()
                .post("/api/tester/login")
                .then()
                .statusCode(200)  
                .body("$", not(emptyOrNullString()))  
                .extract()
                .response();


        String accessToken = response.path("accessToken");
        System.out.println("Received token: " + accessToken);

        assertEquals(response.getStatusCode(), 200, "Expected status code 200");
        assertNotNull(accessToken, "Token should not be null");
        assertFalse(accessToken.isEmpty(), "Token should not be empty");
    }
}
