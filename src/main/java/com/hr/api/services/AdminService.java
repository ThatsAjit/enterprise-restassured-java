package com.hr.api.services;

import com.hr.api.client.ApiClient;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

/** /api/v2/admin: job titles, system users, employment statuses and locations. */
public class AdminService {

    private final ApiClient client;

    public AdminService(ApiClient client) {
        this.client = client;
    }

    public Response jobTitles(int limit) {
        return given().spec(client.spec()).queryParam("limit", limit).get("/api/v2/admin/job-titles");
    }

    public Response createJobTitle(String title, String description) {
        return given().spec(client.spec())
                .body(Map.of("title", title, "description", description, "note", ""))
                .post("/api/v2/admin/job-titles");
    }

    public Response deleteJobTitles(List<Integer> ids) {
        return given().spec(client.spec()).body(Map.of("ids", ids)).delete("/api/v2/admin/job-titles");
    }

    public Response users(int limit) {
        return given().spec(client.spec()).queryParam("limit", limit).get("/api/v2/admin/users");
    }

    public Response usersNamed(String username) {
        return given().spec(client.spec()).queryParam("username", username).get("/api/v2/admin/users");
    }

    public Response employmentStatuses(int limit) {
        return given().spec(client.spec()).queryParam("limit", limit).get("/api/v2/admin/employment-statuses");
    }

    public Response locations(int limit) {
        return given().spec(client.spec()).queryParam("limit", limit).get("/api/v2/admin/locations");
    }
}
