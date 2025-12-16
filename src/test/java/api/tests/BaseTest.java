package api.tests;



import api.tests.ConfigReader;
import api.tests.TokenManager;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.AfterSuite;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BaseTest {
    protected static String token;
    protected static String contactId;
    protected static ExtentReports extent;
    protected static ExtentTest test;
    
    @BeforeClass
    public void setup() {
     //   RestAssured.baseURI = ConfigReader.getProperty("base.url");
        
        // Initialize Extent Reports
        if (extent == null) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(
                "test-output/ExtentReport_" + timestamp + ".html"
            );
            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);
        }
    }
    
    @AfterMethod
    public void afterMethod(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            test.fail("Test Failed: " + result.getThrowable());
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            test.pass("Test Passed");
        } else {
            test.skip("Test Skipped");
        }
        extent.flush();
    }
    
    @AfterSuite
    public void tearDown() {
        if (extent != null) {
            extent.flush();
        }
    }
    
    protected void logResponse(Response response) {
        test.info("Status Code: " + response.getStatusCode());
        test.info("Response Body: " + response.getBody().asPrettyString());
    }
}