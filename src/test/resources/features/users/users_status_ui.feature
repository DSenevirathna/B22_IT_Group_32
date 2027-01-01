@um @ui @restore-user
Feature: Activate and deactivate from the Admin screens

  @UM-UI-05
  Scenario: Deactivation with confirmation
    Given the account user is "Active"
    And I am logged in to the Admin App as admin
    And I find user on the Users page
    When I press "Deactivate" on the row of user
    Then the confirmation should ask "Are you sure you want to deactivate user?"
    When I confirm the dialog
    Then the Users page should show "User deactivated successfully."
    And the row of user should show "Inactive" with the action "Activate"

  @UM-UI-07
  Scenario: Activation without confirmation
    Given the account user is "Inactive"
    And I am logged in to the Admin App as admin
    And I find user on the Users page
    When I press "Activate" on the row of user
    Then no confirmation dialog should appear
    And the Users page should show "User activated successfully."
    And the row of user should show "Active" with the action "Deactivate"
    And the row of user should offer no other action

  @UM-UI-08
  Scenario: A client session ends after deactivation
    Given the account user is "Active"
    And user is logged in to the Client App in a second window
    And I am logged in to the Admin App as admin
    And I find user on the Users page
    When I press "Deactivate" on the row of user
    And I confirm the dialog
    Then the Users page should show "User deactivated successfully."
    And reloading the client window should show the login page with "Your account is inactive. Please contact support."

  @UM-UI-09
  Scenario: An inactive client cannot log in on screen
    Given the account user is "Inactive"
    When a guest logs in to the Client App with password "User@123"
    Then the Users page should show "Your account is inactive. Please contact support."
    When a guest logs in to the Client App with password "Wrong@123"
    Then the Users page should show "Invalid username or password."
    When the guest chooses Continue as Guest
    Then the plant catalogue should open
