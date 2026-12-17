package com.hr.api.bdd.steps;

import com.hr.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/** Emergency contacts of the employee created in the scenario, plus the admin reference lists. */
public class ContactSteps {
    private final ScenarioContext ctx;
    /** Id of the last emergency contact added in this scenario; step classes are created per scenario. */
    private Integer contactId;

    public ContactSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    /** The API expects every phone key to be present, even when empty. */
    private static Map<String, Object> payload(String name, String relationship, String homePhone, String mobilePhone) {
        Map<String, Object> body = new LinkedHashMap<>();
        if (name != null) {
            body.put("name", name);
        }
        body.put("relationship", relationship);
        body.put("homePhone", homePhone);
        body.put("mobilePhone", mobilePhone);
        body.put("officePhone", "");
        return body;
    }

    private void add(Map<String, Object> body) {
        Response r = ctx.employees().addEmergencyContact(ctx.employeeNumber(), body);
        ctx.lastResponse(r);
        if (r.statusCode() == 200 && r.path("data.id") != null) {
            contactId = Integer.parseInt(String.valueOf((Object) r.path("data.id")));
        }
    }

    @When("I add an emergency contact with:")
    public void iAddAnEmergencyContactWith(Map<String, String> row) {
        add(payload(row.get("name"), row.getOrDefault("relationship", ""),
                row.getOrDefault("home phone", ""), row.getOrDefault("mobile phone", "")));
    }

    @Given("an emergency contact {string} who is their {string} exists")
    public void anEmergencyContactExists(String name, String relationship) {
        add(payload(name, relationship, "0201234567", ""));
        assertEquals(ctx.lastResponse().statusCode(), 200, "Could not add emergency contact: " + ctx.lastResponse().asString());
    }

    @When("I add an emergency contact without a name")
    public void iAddAnEmergencyContactWithoutAName() {
        add(payload(null, "Brother", "0201234567", ""));
    }

    @When("I list that employee's emergency contacts")
    public void iListThatEmployeesEmergencyContacts() {
        ctx.lastResponse(ctx.employees().emergencyContacts(ctx.employeeNumber()));
    }

    @When("I delete that emergency contact")
    public void iDeleteThatEmergencyContact() {
        assertNotNull(contactId, "No emergency contact has been added in this scenario");
        ctx.lastResponse(ctx.employees().deleteEmergencyContacts(ctx.employeeNumber(), List.of(contactId)));
    }

    @Then("the emergency contact list has {int} entries")
    public void theEmergencyContactListHasEntries(int count) {
        List<Object> data = ctx.lastResponse().path("data");
        int total = ctx.lastResponse().path("meta.total");
        assertEquals(data.size(), count, "rows in " + ctx.lastResponse().asString());
        assertEquals(total, count, "meta.total");
    }

    @Then("the emergency contact names include:")
    public void theEmergencyContactNamesInclude(List<String> expected) {
        List<String> names = ctx.lastResponse().path("data.name");
        for (String name : expected) {
            assertTrue(names.contains(name), name + " in " + names);
        }
    }

    @When("I list {int} employment statuses")
    public void iListEmploymentStatuses(int limit) {
        ctx.lastResponse(ctx.admin().employmentStatuses(limit));
    }

    @Then("the employment status list has {int} entries and every entry has an id and a name")
    public void theEmploymentStatusListHasEntries(int count) {
        List<Integer> ids = ctx.lastResponse().path("data.id");
        List<String> names = ctx.lastResponse().path("data.name");
        assertEquals(ids.size(), count, "rows in " + ctx.lastResponse().asString());
        assertTrue(ids.stream().allMatch(id -> id != null && id > 0), "Ids: " + ids);
        assertTrue(names.stream().allMatch(n -> n != null && !n.isBlank()), "Blank names in " + names);
    }

    @Then("the employment status list reports a total of at least {int}")
    public void theEmploymentStatusListReportsATotalOfAtLeast(int min) {
        int total = ctx.lastResponse().path("meta.total");
        assertTrue(total >= min, "total was " + total);
    }

    @When("I list {int} locations")
    public void iListLocations(int limit) {
        ctx.lastResponse(ctx.admin().locations(limit));
    }

    @Then("every location has a name, a city and a country code")
    public void everyLocationHasANameACityAndACountryCode() {
        List<Map<String, Object>> data = ctx.lastResponse().path("data");
        assertTrue(!data.isEmpty(), "No locations in " + ctx.lastResponse().asString());
        for (int i = 0; i < data.size(); i++) {
            String name = ctx.lastResponse().path("data[" + i + "].name");
            String city = ctx.lastResponse().path("data[" + i + "].city");
            String code = ctx.lastResponse().path("data[" + i + "].country.countryCode");
            assertTrue(name != null && !name.isBlank(), "Blank name at " + i);
            assertTrue(city != null && !city.isBlank(), "Blank city for " + name);
            assertTrue(code != null && code.length() == 2, "Country code for " + name + " was " + code);
        }
    }
}
