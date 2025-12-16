package api.tests;

import api.models.Contact;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import static org.hamcrest.Matchers.*;

public class ContactTests extends BaseTest {
    
    @Test(priority = 5, description = "Test Case 5: Add Contact")
    public void testAddContact() {
        test = extent.createTest("Add Contact", "Test adding a new contact");
        
        Contact newContact = new Contact();
        newContact.setFirstName("John");
        newContact.setLastName("Doe");
        newContact.setBirthdate("1970-01-01");
        newContact.setEmail("jdoe@fake.com");
        newContact.setPhone("8005555555");
        newContact.setStreet1("1 Main St.");
        newContact.setStreet2("Apartment A");
        newContact.setCity("Anytown");
        newContact.setStateProvince("KS");
        newContact.setPostalCode("12345");
        newContact.setCountry("USA");
        
        Response response = RestAssured
            .given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body(newContact)
            .when()
                .post("/contacts")
            .then()
                .statusCode(201)
                .body("_id", notNullValue())
                .extract().response();
        
        contactId = response.path("_id");
        logResponse(response);
    }
    
    @Test(priority = 6, description = "Test Case 6: Get Contact List")
    public void testGetContactList() {
        test = extent.createTest("Get Contact List", "Test retrieving all contacts");
        
        Response response = RestAssured
            .given()
                .header("Authorization", "Bearer " + token)
            .when()
                .get("/contacts")
            .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .extract().response();
        
        logResponse(response);
    }
    
    @Test(priority = 7, description = "Test Case 7: Get Specific Contact")
    public void testGetContact() {
        test = extent.createTest("Get Contact", "Test retrieving specific contact by ID");
        
        Response response = RestAssured
            .given()
                .header("Authorization", "Bearer " + token)
                .pathParam("id", contactId)
            .when()
                .get("/contacts/{id}")
            .then()
                .statusCode(200)
                .body("_id", equalTo(contactId))
                .body("firstName", equalTo("John"))
                .extract().response();
        
        logResponse(response);
    }
    
    @Test(priority = 8, description = "Test Case 8: Update Full Contact")
    public void testUpdateFullContact() {
        test = extent.createTest("Update Full Contact", "Test updating all contact fields");
        
        Contact updatedContact = new Contact();
        updatedContact.setFirstName("Amy");
        updatedContact.setLastName("Miller");
        updatedContact.setBirthdate("1992-02-02");
        updatedContact.setEmail("amiller@fake.com");
        updatedContact.setPhone("8005554242");
        updatedContact.setStreet1("13 School St.");
        updatedContact.setStreet2("Apt. 5");
        updatedContact.setCity("Washington");
        updatedContact.setStateProvince("QC");
        updatedContact.setPostalCode("A1A1A1");
        updatedContact.setCountry("Canada");
        
        Response response = RestAssured
            .given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .pathParam("id", contactId)
                .body(updatedContact)
            .when()
                .put("/contacts/{id}")
            .then()
                .statusCode(200)
                .body("email", equalTo("amiller@fake.com"))
                .extract().response();
        
        logResponse(response);
    }
    
    @Test(priority = 9, description = "Test Case 9: Update Partial Contact")
    public void testUpdatePartialContact() {
        test = extent.createTest("Update Partial Contact", "Test updating specific contact fields");
        
        String partialUpdate = "{\"firstName\": \"Anna\"}";
        
        Response response = RestAssured
            .given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .pathParam("id", contactId)
                .body(partialUpdate)
            .when()
                .patch("/contacts/{id}")
            .then()
                .statusCode(200)
                .body("firstName", equalTo("Anna"))
                .extract().response();
        
        logResponse(response);
    }
}