import io.qameta.allure.*;
import io.restassured.RestAssured;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.hamcrest.Matchers;
import org.testng.annotations.Test;

import java.io.File;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;

public class APITest {
@Test
@Epic("User Data")
@Story("Get User Data Based on Specific Page")
@Description("This is test for get all user in page 1")
@Severity(SeverityLevel.CRITICAL)
@Owner("Febrio")
    public void getUserTest(){
    RestAssured.baseURI = "https://reqres.in/";
    //Test GET api/users?page=1 with total data 6 per page
    Response responses = given()
            .header("Authorization", "reqres_7ec4d5245de14be99baef5547bc3de98")
            .header("x-api-key", "reqres_7ec4d5245de14be99baef5547bc3de98")
            .header("User-Agent", "Mozilla/5.0")
            .header("Accept", "application/json")
            .get("api/users?page=1");

    attachResponse(responses.getBody().asString());

    responses.then()
            .log().all() //log().all() is used to print the entire request to console (optional)
            .assertThat().statusCode(200) //assert the status code to be 200 (OK)
            .assertThat().body("page", Matchers.equalTo(1)) //assert that we access the correct page
            .assertThat().body("data.id", Matchers.hasSize(6)); //assert that the data has 6 entries

}

@Test
@Epic("User Data")
@Story("Get User Data and Compare it Based on the JSON Schema")
@Description("This is test for get all user in page 1")
@Severity(SeverityLevel.CRITICAL)
@Owner("Febrio")
public void testSchemaGetListUsers(){
    File jsonSchema = new File("src/test/resources/jsonSchema/getListUserSchema.json");

    RestAssured.baseURI = "https://reqres.in/";
    //Test GET api/users?page=1 with total data 6 per page
    Response responses = given()
            .header("Authorization", "reqres_7ec4d5245de14be99baef5547bc3de98")
            .header("x-api-key", "reqres_7ec4d5245de14be99baef5547bc3de98")
            .header("User-Agent", "Mozilla/5.0")
            .header("Accept", "application/json")
            .get("api/users?page=1");

    responses.then()
            .log().all() //log().all() is used to print the entire request to console (optional)
            .assertThat().statusCode(200) //assert the status code to be 200 (OK)
            .assertThat().body("page", Matchers.equalTo(1)) //assert that we access the correct page
            .assertThat().body(JsonSchemaValidator.matchesJsonSchema(jsonSchema));

    attachStatusCode(responses.getStatusCode());


}

@Test
@Epic("User Data")
@Story("Post User Data")
@Description("This is positive test for post user data")
@Severity(SeverityLevel.CRITICAL)
@Owner("Febrio")
public void PositiveTestPostCreateUser(){
    RestAssured.baseURI = "https://reqres.in/";
    // Request body (payload)
    String requestBody = """
                {
                  "name": "Iky",
                  "job": "QA Engineer"
                }
                """;

    Response responses = given()
            // Headers
            .header("Authorization", "reqres_7ec4d5245de14be99baef5547bc3de98")
            .header("User-Agent", "Mozilla/5.0")
            .header("Accept", "application/json")
            .header("Content-Type", "application/json")

            // Body
            .body(requestBody)

            .when()
            .post("api/users");

    responses.then()
            .log().all()
            .assertThat().statusCode(201)
            .assertThat().body("name", Matchers.equalTo("Iky"))
            .assertThat().body("job", Matchers.equalTo("QA Engineer"))
            .assertThat().body("id", Matchers.notNullValue())
            .assertThat().body("createdAt", Matchers.notNullValue());

    attachStatusCode(responses.getStatusCode());

}

    @Test
    @Epic("User Data")
    @Story("Post User Data")
    @Description("This is positive test for post user data")
    @Severity(SeverityLevel.CRITICAL)
    @Owner("Febrio")
    public void NegativetestPostCreateUser(){
        RestAssured.baseURI = "https://reqres.in/";
        // Request body (payload)
        String requestBody = """
                {
                  "name": 1,
                  "job": "QA Engineer"
                }
                """;

        Response responses = given()
                // Headers
                .header("Authorization", "reqres_7ec4d5245de14be99baef5547bc3de98")
                .header("User-Agent", "Mozilla/5.0")
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")

                // Body
                .body(requestBody)

                .when()
                .post("api/users");

        responses.then()
                .log().all()
                .assertThat().statusCode(400)
                .assertThat().body("name", Matchers.equalTo("Iky"))
                .assertThat().body("job", Matchers.equalTo("QA Engineer"))
                .assertThat().body("id", Matchers.notNullValue())
                .assertThat().body("createdAt", Matchers.notNullValue());

        attachStatusCode(responses.getStatusCode());

    }


    @Test
    @Epic("User Data")
    @Story("Update User Data Using Patch")
    @Description("This is test for Update User Data using Patch")
    @Severity(SeverityLevel.CRITICAL)
    @Owner("Febrio")
    public void PositiveUpdateUserPatchTest() {

        RestAssured.baseURI = "https://reqres.in/";

        // Partial update payload
        String requestBody = """
                {
                  "job": "Senior QA Engineer"
                }
                """;

        Response responses = given()
                // Headers (same reasoning as GET & POST)
                .header("Authorization", "reqres_7ec4d5245de14be99baef5547bc3de98")
                .header("User-Agent", "Mozilla/5.0")
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")

                // Body
                .body(requestBody)

                .when()
                .patch("api/users/2");

        responses.then()
                .log().all()
                .assertThat().statusCode(200)
                .assertThat().body("job", Matchers.equalTo("Senior QA Engineer"))
                .assertThat().body("updatedAt", Matchers.notNullValue());

        attachStatusCode(responses.getStatusCode());
    }

    @Test
    @Epic("User Data")
    @Story("Update User Data Using Patch")
    @Description("This is negative test for Update User Data using Patch")
    @Severity(SeverityLevel.CRITICAL)
    @Owner("Febrio")
    public void NegativeUpdateUserPatchTest() {

        RestAssured.baseURI = "https://reqres.in/";

        // Partial update payload
        String requestBody = """
                {
                  "job": 1
                }
                """;

        Response responses = given()
                // Headers (same reasoning as GET & POST)
                .header("Authorization", "reqres_7ec4d5245de14be99baef5547bc3de98")
                .header("User-Agent", "Mozilla/5.0")
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")

                // Body
                .body(requestBody)

                .when()
                .patch("api/users/2");

        responses.then()
                .log().all()
                .assertThat().statusCode(400)
                .assertThat().body("job", Matchers.equalTo("Senior QA Engineer"))
                .assertThat().body("updatedAt", Matchers.notNullValue());

        attachStatusCode(responses.getStatusCode());
    }

    @Test
    @Epic("User Data")
    @Story("Boundaries Test")
    @Description("This is positive test for boundaries value when the user update" +
            "Expectation:" +
            "(1) Page is limited from 1-100," +
            "(2) Total per page is limited from 1-100")
    @Severity(SeverityLevel.CRITICAL)
    @Owner("Febrio")
    public void PositiveBoundariesTest() {

        RestAssured.baseURI = "https://reqres.in/";

        // Partial update payload
        String requestBody = """
                {
                  "page": 2,
                  "per_page":1,
                  "support": "N/A",
                  "total": 10,
                  "total_pages": 100
                }
                """;

        Response response = given()
                // Headers (same reasoning as GET & POST)
                .header("Authorization", "reqres_7ec4d5245de14be99baef5547bc3de98")
                .header("User-Agent", "Mozilla/5.0")
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")

                // Body
                .body(requestBody)

                .when()
                .patch("api/users/2");

        response.then()
                .log().all()
                .assertThat().statusCode(200);

        attachStatusCode(response.getStatusCode());
    }

    @Epic("User Data")
    @Story("Boundaries Test")
    @Description("This is negative test for boundaries value when the user update" +
            "Expectation:" +
            "(1) Page is limited from 1-100," +
            "(2) Total per page is limited from 1-100")
    @Severity(SeverityLevel.CRITICAL)
    @Owner("Febrio")
    @Test
    public void NegativeBoundariesTest() {

        RestAssured.baseURI = "https://reqres.in/";

        // Partial update payload
        String requestBody = """
                {
                  "page": 2,
                  "per_page":1,
                  "support": "N/A",
                  "total": 10,
                  "total_pages": 1000000000
                }
                """;

        Response responses = given()
                // Headers (same reasoning as GET & POST)
                .header("Authorization", "reqres_7ec4d5245de14be99baef5547bc3de98")
                .header("User-Agent", "Mozilla/5.0")
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")

                // Body
                .body(requestBody)

                .when()
                .patch("api/users/2");

        responses.then()
                .log().all()
                .assertThat().statusCode(400);

        attachStatusCode(responses.getStatusCode());
    }

    @Attachment(value = "API Response", type = "text/plain")
    private String attachResponse(String response){
        return response;
    }

    @Attachment(value = "Status Code", type = "text/plain")
    private int attachStatusCode(int response){
        return response;
    }

}

