@reg @api
Feature: Registration API
  Client registration through POST /api/client/public/auth/register (SRS 7.2, 4.3, 4.7).
  Expected messages use the SRS v2.2 wording.

  @REG-API-01
  Scenario: Register a client with valid data
    When I register through the API with a unique username and email
    Then the response status should be 201
    And the message should be "Registration successful. Please log in."
    And the registered account should have role "CLIENT" and status "ACTIVE"
    And the registration response should not contain a password or token