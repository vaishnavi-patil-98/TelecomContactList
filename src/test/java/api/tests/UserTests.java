package api.tests;

import api.models.User;
import api.utils.ConfigReader;
import api.utils.TokenManager;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import org.testng.annotations.BeforeMethod;
import static org.hamcrest.Matchers.*;

public class UserTests extends BaseTest {
    private User testUser;
    private String originalEmail;
    
    @BeforeMethod
    public void setupTestData() {
        testUser = new User(
            "Test",
            "User",
            "test" + System.currentTimeMillis() + "@fake.com",
            "myPassword"
        );
        originalEmail = testUser.getEmail();
    }
    
    @Test(priority = 1, description = "Test Case 1: Add New User")
    public void testAddNewUser() {
        test = extent.createTest("Add New User", "Test adding a new user to the system");
        
        Response response = RestAssured
            .given()
                .contentType("application/json")
                .body(testUser)
            .when()
                .post("/users")
            .then()
                .statusCode(201)
                .body("_id", notNullValue())
                .extract().response();
        
        token = response.path("token");
     //   TokenManager.setToken(token);
        logResponse(response);
        test.pass("User created successfully with token: " + token);
    }
    
    @Test(priority = 2, description = "Test Case 2: Get User Profile")
    public void testGetUserProfile() {
        test = extent.createTest("Get User Profile", "Test retrieving user profile with token");
        
        Response response = RestAssured
            .given()
                .header("Authorization", "Bearer " + token)
            .when()
                .get("/users/me")
            .then()
                .statusCode(200)
                .body("firstName", equalTo("Test"))
                .body("lastName", equalTo("User"))
                .body("email", equalTo(originalEmail))
                .extract().response();
        
        logResponse(response);
    }
    
    @Test(priority = 3, description = "Test Case 3: Update User")
    public void testUpdateUser() {
        test = extent.createTest("Update User", "Test updating user information");
        
        User updatedUser = new User(
            "Updated",
            "Username",
            "test2@fake.com",
            "myNewPassword"
        );
        
        Response response = RestAssured
            .given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body(updatedUser)
            .when()
                .patch("/users/me")
            .then()
                .statusCode(200)
                .extract().response();
        
        logResponse(response);
    }
    
    @Test(priority = 4, description = "Test Case 4: Login User")
    public void testLoginUser() {
        test = extent.createTest("Login User", "Test user login functionality");
        
        User loginUser = new User();
        loginUser.setEmail("test2@fake.com");
        loginUser.setPassword("myNewPassword");
        
        Response response = RestAssured
            .given()
                .contentType("application/json")
                .body(loginUser)
            .when()
                .post("/users/login")
            .then()
                .statusCode(200)
                .body("token", notNullValue())
                .extract().response();
        
        token = response.path("token");
        logResponse(response);
    }
    
    @Test(priority = 10, description = "Test Case 10: Logout User")
    public void testLogoutUser() {
        test = extent.createTest("Logout User", "Test user logout functionality");
        
        Response response = RestAssured
            .given()
                .header("Authorization", "Bearer " + token)
            .when()
                .post("/users/logout")
            .then()
                .statusCode(200)
                .extract().response();
        
        logResponse(response);
    }
}