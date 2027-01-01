@reg @ui
Feature: Registration UI
  The Client App registration page at /client/register (SRS 7.1, 7.2, 6.6).
  Expected messages use the SRS v2.2 wording.

  @REG-UI-01
  Scenario: The registration page shows its title and mandatory fields
    When open the registration page
    Then the registration page title should be "Create an account"
    And every registration field should be shown and marked as mandatory

  @REG-UI-02
  Scenario: Password and Confirm Password mask the input
    When open the registration page
    And type "Secret@123" in the registration Password and Confirm Password fields
    Then the registration Password and Confirm Password fields should mask the input

  @REG-UI-03
  Scenario: A successful registration goes to the Client login page with the success message
    When submit the registration form with valid unique details
    Then the Client login page should open
    And the login card should show the registration message "Registration successful. Please log in."

  @REG-UI-04
  Scenario: The user is not logged in automatically after registering
    When submit the registration form with valid unique details
    Then the Client login page should open
    And the header should show the Login and Register links
    And the header should not show a username, My Purchases or Logout

  @REG-UI-05
  Scenario: Submitting the empty form shows a required message for every field
    When submit the registration form without filling any field
    Then every registration field should show its required message
    And the registration page should still be shown

  Scenario Outline: The registration page shows the field error and does not register
    When submit the registration form with full name "<fullName>", email "<email>", username "<username>", password "<password>" and confirm password "<confirm>"
    Then the registration field "<field>" should show the error "<message>"
    And the registration page should still be shown

    @REG-UI-06
    Examples: Username with an invalid character
      | fullName     | email                 | username | password   | confirm    | field    | message                                                    |
      | Nimal Perera | sym{unique}@test.com  | nimal@01 | Secret@123 | Secret@123 | Username | Username can only contain letters, numbers and underscores |

    @REG-UI-07
    Examples: Email of an existing account
      | fullName     | email                 | username      | password   | confirm    | field | message                     |
      | Nimal Perera | user@qatraining.local | dup{unique}   | Secret@123 | Secret@123 | Email | Email is already registered |

    @REG-UI-08
    Examples: Password without an uppercase letter
      | fullName     | email                 | username      | password   | confirm    | field    | message                                                                                |
      | Nimal Perera | up{unique}@test.com   | up{unique}    | secret@123 | secret@123 | Password | Password must contain at least one uppercase letter, one lowercase letter and one number |

    @REG-UI-09
    Examples: Password one below the minimum length
      | fullName     | email                 | username      | password | confirm | field    | message                                      |
      | Nimal Perera | pw{unique}@test.com   | pw{unique}    | Secr@12  | Secr@12 | Password | Password must be between 8 and 20 characters |

    @REG-UI-10
    Examples: Confirm Password different from Password
      | fullName     | email                 | username      | password   | confirm    | field            | message                |
      | Nimal Perera | mm{unique}@test.com   | mm{unique}    | Secret@123 | Secret@124 | Confirm Password | Passwords do not match |

    @REG-UI-11
    Examples: Username of an existing account
      | fullName     | email                 | username | password   | confirm    | field    | message                   |
      | Nimal Perera | du{unique}@test.com   | user     | Secret@123 | Secret@123 | Username | Username is already taken |

    @REG-UI-13
    Examples: Email without the @ symbol
      | fullName     | email                   | username   | password   | confirm    | field | message                            |
      | Nimal Perera | nimal.{unique}.test.com | at{unique} | Secret@123 | Secret@123 | Email | Please enter a valid email address |

      
  @REG-UI-12
  Scenario: A logged-in Client who opens the registration page is sent to the Plant Catalog
    Given the default client is logged in to the Client App for the registration tests
    When go to the registration page address
    Then the browser should be redirected to the Plant Catalog

  @REG-UI-14
  Scenario: A new registration appears as an Active client in the Admin App
    When submit the registration form with valid unique details
    Then the Client login page should open
    When I am logged in to the Admin App as admin
    Then the Admin Users list should show the new client as Active

  @REG-UI-15
  Scenario: The username of an inactive account stays reserved
    Given an inactive client account exists for the registration tests
    When submit the registration form with the username of the inactive client
    Then the registration field "Username" should show the error "Username is already taken"
    And the registration page should still be shown