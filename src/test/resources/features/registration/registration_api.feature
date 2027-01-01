@reg @api
Feature: Registration API
  Client registration through POST /api/client/public/auth/register (SRS 7.2, 4.3, 4.7).
  Expected messages use the SRS v2.2 wording.

  @REG-API-01
  Scenario: Register a client with valid data
    When register through the API with a unique username and email
    Then the response status should be 201
    And the message should be "Registration successful. Please log in."
    And the registered account should have role "CLIENT" and status "ACTIVE"
    And the registration response should not contain a password or token

  # BUG-REG-API-01: an account registered through the API cannot log in (404 "User not found"),
  # so this scenario is expected to FAIL at the login step
  @REG-API-01 @known-bug @BUG-REG-API-01
  Scenario: A client registered through the API can log in with the new account
    When register through the API with a unique username and email
    Then the response status should be 201
    When log in to the Client API with the newly registered account
    Then the response status should be 200
    And the message should be "Login successful"

  @REG-API-02
  Scenario: An extra "role" field still creates a Client
    When register through the API with an extra field "role" set to "ADMIN"
    Then the response status should be 201
    And the registered account should have role "CLIENT" and status "ACTIVE"

  @REG-API-03
  Scenario: An empty body returns one required message per field
    When register through the API with an empty JSON body
    Then the response status should be 400
    And the message should be "Validation failed"
    And the error for "fullName" should be "Full name is required"
    And the error for "email" should be "Email is required"
    And the error for "username" should be "Username is required"
    And the error for "password" should be "Password is required"
    And the error for "confirmPassword" should be "Please confirm your password"

  @REG-API-04
  Scenario: Full name is trimmed before the length rule is checked
    When register through the API with "fullName" set to "  A  "
    Then the response status should be 400
    And the error for "fullName" should be "Full name must be between 2 and 50 characters"

  @REG-API-05
  Scenario: Email above the maximum length is rejected
    When register through the API with an email of 101 characters
    Then the response status should be 400
    And the error for "email" should be "Email must not exceed 100 characters"

  @REG-API-06
  Scenario: Email with a one-letter top-level domain is rejected
    When register through the API with "email" set to "tld{unique}@mail.c"
    Then the response status should be 400
    And the error for "email" should be "Please enter a valid email address"

  Scenario Outline: A username or email that is already used is rejected (case-insensitive)
    When register through the API with "<field>" set to "<value>"
    Then the response status should be 409
    And the error for "<field>" should be "<message>"

    @REG-API-07
    Examples: Existing email in upper case
      | field    | value                 | message                     |
      | email    | USER@QATRAINING.LOCAL | Email is already registered |

    @REG-API-11
    Examples: Existing username in upper case
      | field    | value | message                   |
      | username | USER  | Username is already taken |

    @REG-API-12
    Examples: Reserved Admin username
      | field    | value | message                   |
      | username | admin | Username is already taken |

  Scenario Outline: Username length outside 4 to 20 characters is rejected
    When register through the API with a unique username of <length> characters
    Then the response status should be 400
    And the error for "username" should be "Username must be between 4 and 20 characters"

    @REG-API-08
    Examples: One below the minimum
      | length |
      | 3      |

    @REG-API-10
    Examples: One above the maximum
      | length |
      | 21     |

  @REG-API-09
  Scenario: A username of exactly 4 characters is accepted
    When register through the API with a unique username of 4 characters
    Then the response status should be 201
    And the registered username should be the one sent

  @REG-API-13
  Scenario: Spaces around the username are trimmed
    When register through the API with a unique username surrounded by spaces
    Then the response status should be 201
    And the registered username should be the one sent, without the spaces

  @REG-API-14
  Scenario: The password is not trimmed
    When register through the API with password " Secret@123 " and confirm password "Secret@123"
    Then the response status should be 400
    And the error for "confirmPassword" should be "Passwords do not match"
    
  @REG-API-15
  Scenario: Uniqueness is checked only after the other rules pass
    When register through the API with username "USER" and password "Sec1"
    Then the response status should be 400
    And the error for "password" should be "Password must be between 8 and 20 characters"
    And the registration response should have no error for "username"