@contacts
Feature: Emergency contacts and reference data
  Every employee keeps a list of emergency contacts, and the admin area publishes the employment
  statuses and locations that employee records refer to. Each scenario creates its own employee.

  Background:
    Given I am logged in as the demo administrator

  Scenario: An emergency contact can be added to an employee
    Given an employee exists with:
      | first name  | Nia        |
      | last name   | Pillai     |
      | employee id | NP{unique} |
    When I add an emergency contact with:
      | name         | Riya Pillai |
      | relationship | Sister      |
      | home phone   | 0201234567  |
      | mobile phone | 9876501234  |
    Then the response status is 200
    And the response has the fields:
      | data.id        |
      | meta.empNumber |
    And the response contains the fields:
      | data.name         | Riya Pillai |
      | data.relationship | Sister      |
      | data.homePhone    | 0201234567  |
      | data.mobilePhone  | 9876501234  |

  Scenario: The emergency contacts of an employee are listed with a total
    Given an employee exists with:
      | first name  | Arun       |
      | last name   | Pillai     |
      | employee id | AP{unique} |
    And an emergency contact "Riya Pillai" who is their "Sister" exists
    And an emergency contact "Dev Pillai" who is their "Brother" exists
    When I list that employee's emergency contacts
    Then the response status is 200
    And the emergency contact list has 2 entries
    And the emergency contact names include:
      | Riya Pillai |
      | Dev Pillai  |

  Scenario: An emergency contact needs a name
    Given an employee exists with:
      | first name  | Maya       |
      | last name   | Pillai     |
      | employee id | MP{unique} |
    When I add an emergency contact without a name
    Then the response status is 422
    And the invalid parameters are:
      | name |

  Scenario: Deleting an emergency contact empties the list
    Given an employee exists with:
      | first name  | Tara       |
      | last name   | Pillai     |
      | employee id | TP{unique} |
    And an emergency contact "Riya Pillai" who is their "Sister" exists
    When I delete that emergency contact
    Then the response status is 200
    And the deleted ids are returned
    When I list that employee's emergency contacts
    Then the emergency contact list has 0 entries

  Scenario: Employment statuses are listed with ids and names
    When I list 3 employment statuses
    Then the response status is 200
    And the employment status list has 3 entries and every entry has an id and a name
    And the employment status list reports a total of at least 3

  Scenario: Locations are listed with their city and country
    When I list 2 locations
    Then the response status is 200
    And every location has a name, a city and a country code
