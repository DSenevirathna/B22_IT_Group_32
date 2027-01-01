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

  @REG-API-02
  Scenario: An extra "role" field still creates a Client
    When I register through the API with an extra field "role" set to "ADMIN"
    Then the response status should be 201
    And the registered account should have role "CLIENT" and status "ACTIVE"

  @REG-API-03
  Scenario: An empty body returns one required message per field
    When I register through the API with an empty JSON body
    Then the response status should be 400
    And the message should be "Validation failed"
    And the error for "fullName" should be "Full name is required"
    And the error for "email" should be "Email is required"
    And the error for "username" should be "Username is required"
    And the error for "password" should be "Password is required"
    And the error for "confirmPassword" should be "Please confirm your password"

  @REG-API-09
  Scenario: A username of exactly 4 characters is accepted
    When I register through the API with a unique username of 4 characters
    Then the response status should be 201
    And the registered username should be the one sent

  @REG-API-13
  Scenario: Spaces around the username are trimmed
    When I register through the API with a unique username surrounded by spaces
    Then the response status should be 201
    And the registered username should be the one sent, without the spaces