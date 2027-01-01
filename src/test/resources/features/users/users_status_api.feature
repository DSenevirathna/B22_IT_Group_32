@um @api
Feature: Activate and deactivate users API

  @UM-API-04
  Scenario: Admin deactivates an active client
    Given a fresh client account that is "ACTIVE"
    And I am logged in to the Admin API as admin
    When the admin sends "deactivate" for that client
    Then the response status should be 200
    And the message should be "User deactivated successfully."
    And that client should be listed as "INACTIVE"

  @UM-API-06
  Scenario: Admin activates an inactive client
    Given a fresh client account that is "INACTIVE"
    And I am logged in to the Admin API as admin
    When the admin sends "activate" for that client
    Then the response status should be 200
    And the message should be "User activated successfully."
    And that client should be listed as "ACTIVE"

  @UM-API-05
  Scenario Outline: Repeating the same action is rejected
    Given a fresh client account that is "<status>"
    And I am logged in to the Admin API as admin
    When the admin sends "<action>" for that client
    Then the response status should be 409
    And the message should be "<message>"
    And that client should be listed as "<status>"
    Examples:
      | status   | action     | message                  |
      | INACTIVE | deactivate | User is already inactive |
      | ACTIVE   | activate   | User is already active   |

  @UM-API-07
  Scenario: An unknown user id is not found
    Given I am logged in to the Admin API as admin
    When the admin sends "deactivate" for user id "99999"
    Then the response status should be 404
    And the message should be "User not found"

  @UM-API-07
  Scenario: The admin account cannot be targeted
    Given I am logged in to the Admin API as admin
    When the admin sends "activate" for the admin account
    Then the response status should be 404
    And the message should be "User not found"
