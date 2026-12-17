package com.hr.api.services;

import com.hr.api.client.ApiClient;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

/** /api/v2/pim/employees: list, search, create, personal details, emergency contacts, delete. */
public class EmployeeService {

    private final ApiClient client;

    public EmployeeService(ApiClient client) {
        this.client = client;
    }

    public Response list(int limit) {
        return given().spec(client.spec()).queryParam("limit", limit).get("/api/v2/pim/employees");
    }

    public Response search(String nameOrId) {
        return given().spec(client.spec()).queryParam("nameOrId", nameOrId).get("/api/v2/pim/employees");
    }

    public Response get(int empNumber) {
        return given().spec(client.spec()).get("/api/v2/pim/employees/{n}", empNumber);
    }

    public Response create(Map<String, Object> employee) {
        return given().spec(client.spec()).body(employee).post("/api/v2/pim/employees");
    }

    public Response personalDetails(int empNumber) {
        return given().spec(client.spec()).get("/api/v2/pim/employees/{n}/personal-details", empNumber);
    }

    public Response updatePersonalDetails(int empNumber, Map<String, Object> details) {
        return given().spec(client.spec()).body(details).put("/api/v2/pim/employees/{n}/personal-details", empNumber);
    }

    public Response delete(List<Integer> empNumbers) {
        return given().spec(client.spec()).body(Map.of("ids", empNumbers)).delete("/api/v2/pim/employees");
    }

    public Response emergencyContacts(int empNumber) {
        return given().spec(client.spec()).get("/api/v2/pim/employees/{n}/emergency-contacts", empNumber);
    }

    public Response addEmergencyContact(int empNumber, Map<String, Object> contact) {
        return given().spec(client.spec()).body(contact).post("/api/v2/pim/employees/{n}/emergency-contacts", empNumber);
    }

    public Response deleteEmergencyContacts(int empNumber, List<Integer> ids) {
        return given().spec(client.spec()).body(Map.of("ids", ids)).delete("/api/v2/pim/employees/{n}/emergency-contacts", empNumber);
    }
}
