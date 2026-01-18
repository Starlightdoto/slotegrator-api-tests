package com.slotegrator.tests;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;

import com.slotegrator.models.LoginRequest;
import static io.restassured.RestAssured.given;

public class BaseTest {

    protected static final String BASE_URL = "https://testslotegrator.com";
    protected RequestSpecification requestSpec;
    protected static String accessToken;

    @BeforeClass
    public void setup() {
        requestSpec = new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType(ContentType.JSON)  
                .setAccept(ContentType.JSON)       
                .addFilter(new RequestLoggingFilter())   
                .addFilter(new ResponseLoggingFilter())  
                .build();   

        

        LoginRequest credentials = new LoginRequest("langwacc@gmail.com", "Lc2fPKKb4BAx");
        accessToken = given()
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON)
                .body(credentials)
                .post("/api/tester/login")
                .then()
                .extract()
                .path("accessToken");

        RestAssured.requestSpecification = requestSpec;
    }
}
