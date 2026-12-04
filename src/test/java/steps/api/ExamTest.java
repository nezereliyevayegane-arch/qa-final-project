package steps.api;
import api.AuthApi;
import io.cucumber.java.en.*;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.Assert;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

public class ExamTest {

    private RequestSpecification request;
    private Response response;
    private String endpoint;
    private String examId;
    private String clonedExamId;

    // Define exam request
    @Given("Define exam request")
    public void define_exam_request() {
        request = RestAssured.given();
    }

    // Add base URL
    @Given("Add exam base url {string}")
    public void add_exam_base_url(String baseUrl) {
        Assert.assertNotNull(request, "Request is not initialized");
        request.baseUri(baseUrl);
    }

    // Add endpoint
    @Given("Add exam endpoint {string}")
    public void add_exam_endpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    // Set existing exam ID
    @Given("Set exam ID {string}")
    public void set_exam_id(String id) {
        setExamId(id);
    }

    // Set another teacher's exam ID
    @Given("Set an exam ID {string} belonging to another teacher")
    public void set_an_exam_id_belonging_to_another_teacher(String id) {
        setExamId(id);
    }


    private void setExamId(String id) {
        Assert.assertNotNull(endpoint, "Endpoint is not defined");

        Assert.assertTrue(
                endpoint.contains("{examId}"),
                "Endpoint does not contain {examId}"
        );

        examId = id;
        endpoint = endpoint.replace("{examId}", id);
    }

    // Add headers
    @Given("Add exam header {string} = {string}")
    public void add_exam_header(String key, String value) {

        Assert.assertNotNull(request, "Request is not initialized");

        if (key.equalsIgnoreCase("Authorization")
                && value.equals("Bearer token")) {

            String token = AuthApi.loginAndGetToken();
            request.header(key, "Bearer " + token);

        } else {
            request.header(key, value);
        }
    }

    // Load request body from JSON file
    private void loadRequestBody(String fileName) throws IOException {
        Assert.assertNotNull(request, "Request is not initialized");

        String filePath = "src/test/resources/payloads/" + fileName;

        Assert.assertTrue(
                Files.exists(Paths.get(filePath)),
                "Payload file not found: " + filePath
        );

        String requestBody = Files.readString(Paths.get(filePath));

        Assert.assertFalse(
                requestBody.isBlank(),
                "Payload file is empty: " + filePath
        );

        request.body(requestBody);
    }

    // Add exam request body from file
    @Given("Add exam request body from file {string}")
    public void add_exam_request_body_from_file(String fileName)
            throws IOException {

        loadRequestBody(fileName);
    }

    // Send HTTP method
    @When("Send exam {string} method")
    public void send_exam_method(String method) {

        Assert.assertNotNull(request, "Request is not initialized");
        Assert.assertNotNull(endpoint, "Endpoint is not defined");

        switch (method.toUpperCase()) {

            case "GET":
                response = request.get(endpoint);
                break;

            case "POST":
                response = request.post(endpoint);
                break;

            case "PUT":
                response = request.put(endpoint);
                break;

            case "DELETE":
                response = request.delete(endpoint);
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported HTTP method: " + method
                );
        }

        System.out.println("Request Endpoint: " + endpoint);
        System.out.println("Status Code: " + response.getStatusCode());
        System.out.println("Response Body: " + response.getBody().asString());
    }

    // Check status code
    @Then("Check exam status is {int}")
    public void check_exam_status(int statusCode) {

        Assert.assertNotNull(response, "Response is null");

        Assert.assertEquals(
                response.getStatusCode(),
                statusCode,
                "Unexpected HTTP status code"
        );
    }

    // Check response is not empty
    @Then("Check exam response is not empty")
    public void check_exam_response_is_not_empty() {

        Assert.assertFalse(
                response.getBody().asString().isBlank(),
                "Response body is empty"
        );
    }

    // Check exam list fields
    @Then("Check exam list fields and data types")
    public void check_exam_list_fields_and_data_types() {

        List<Map<String, Object>> exams =
                response.jsonPath().getList("$");

        Assert.assertNotNull(exams, "Exam list is null");
        Assert.assertFalse(exams.isEmpty(), "Exam list is empty");

        for (Map<String, Object> exam : exams) {

            Assert.assertNotNull(exam.get("id"), "Exam ID is missing");
            Assert.assertNotNull(exam.get("title"), "Exam title is missing");
            Assert.assertNotNull(
                    exam.get("durationMinutes"),
                    "Duration is missing"
            );
            Assert.assertNotNull(
                    exam.get("totalMarks"),
                    "Total marks are missing"
            );
            Assert.assertNotNull(
                    exam.get("examType"),
                    "Exam type is missing"
            );
        }
    }

    // Check returned exam ID
    @Then("Check returned exam ID matches the requested ID")
    public void check_returned_exam_id_matches() {

        Assert.assertNotNull(response, "Response is null");

        String returnedId = response.jsonPath().getString("id");

        Assert.assertEquals(
                returnedId,
                examId,
                "Returned exam ID does not match requested ID"
        );
    }

    // Check exam details
    @Then("Check exam details are returned correctly")
    public void check_exam_details_are_returned() {

        Assert.assertNotNull(response, "Response is null");

        Assert.assertNotNull(
                response.jsonPath().getString("title"),
                "Exam title is missing"
        );

        Assert.assertNotNull(
                response.jsonPath().get("durationMinutes"),
                "Exam duration is missing"
        );

        Assert.assertNotNull(
                response.jsonPath().get("totalMarks"),
                "Exam total marks are missing"
        );
    }

    // Check exam not found response
    @Then("Check exam not found error response")
    public void check_exam_not_found_error_response() {

        Assert.assertFalse(
                response.getBody().asString().isBlank(),
                "Exam not found response body is empty"
        );
    }

    // Check invalid ID response
    @Then("Check invalid exam ID validation response")
    public void check_invalid_exam_id_validation_response() {

        Assert.assertFalse(
                response.getBody().asString().isBlank(),
                "Invalid ID validation response body is empty"
        );
    }

    // Check access denied response
    @Then("Check access denied error response")
    public void check_access_denied_error_response() {

        Assert.assertFalse(
                response.getBody().asString().isBlank(),
                "Access denied response body is empty"
        );
    }

    // Check cloned exam response
    @Then("Check cloned exam response is returned")
    public void check_cloned_exam_response_is_returned() {

        Assert.assertNotNull(response, "Response is null");

        Assert.assertFalse(
                response.getBody().asString().isBlank(),
                "Clone response body is empty"
        );

        Assert.assertNotNull(
                response.jsonPath().get("id"),
                "Cloned exam ID is missing"
        );
    }

    // Save cloned exam ID
    @Then("Save cloned exam ID")
    public void save_cloned_exam_id() {

        clonedExamId = response.jsonPath().getString("id");

        Assert.assertNotNull(
                clonedExamId,
                "Cloned exam ID could not be saved"
        );

        System.out.println("Cloned Exam ID: " + clonedExamId);
    }

    // Save ID of newly created exam
    @Then("Save created exam ID")
    public void save_created_exam_id() {

        Assert.assertNotNull(response, "Response is null");

        examId = response.jsonPath().getString("id");

        Assert.assertNotNull(examId, "Created exam ID is missing");
        Assert.assertFalse(examId.isBlank(), "Created exam ID is empty");

        System.out.println("Created Exam ID: " + examId);
    }

    // Set saved exam ID in GET endpoint
    @Given("Set saved exam ID")
    public void set_saved_exam_id() {

        Assert.assertNotNull(examId, "Saved exam ID is null");
        Assert.assertNotNull(endpoint, "Endpoint is not defined");

        Assert.assertTrue(
                endpoint.contains("{examId}"),
                "Endpoint does not contain {examId}"
        );

        endpoint = endpoint.replace("{examId}", examId);
    }

    // Check created exam response contains ID
    @Then("Check created exam response contains ID")
    public void check_created_exam_response_contains_id() {

        Assert.assertNotNull(response, "Response is null");

        String createdId = response.jsonPath().getString("id");

        Assert.assertNotNull(createdId, "Created exam ID is missing");
        Assert.assertFalse(createdId.isBlank(), "Created exam ID is empty");
    }

    // Check validation error response
    @Then("Check exam validation response is not empty")
    public void check_exam_validation_response_is_not_empty() {

        Assert.assertNotNull(response, "Response is null");

        String responseBody = response.getBody().asString();

        Assert.assertFalse(
                responseBody.isBlank(),
                "Validation error response is empty"
        );
    }
}
