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