@um @api @restore-user
Feature: Inactive client login and old tokens

  @UM-API-09
  Scenario: An old token is rejected after deactivation
    Given the client user is active and logged in with a saved token
    When the saved token is used to list purchases
    Then the response status should be 200
    When the admin changes user with "deactivate"
    And the saved token is used to list purchases
    Then the response status should be 401
    And the message should be "Your account is inactive. Please contact support."

  @UM-API-10
  Scenario Outline: An inactive client cannot log in
    Given the admin changes user with "deactivate"
    When user tries to log in with password "<password>"
    Then the response status should be <status>
    And the message should be "<message>"
    And no token should be returned
    Examples:
      | password  | status | message                                          |
      | User@123  | 403    | Your account is inactive. Please contact support. |
      | Wrong@123 | 401    | Invalid username or password.                    |

  @UM-API-11
  Scenario: A reactivated client must log in again
    Given the client user is active and logged in with a saved token
    And user has bought a plant with the saved token
    And the admin changes user with "deactivate"
    When the admin changes user with "activate"
    Then the response status should be 200
    When the saved token is used to list purchases
    Then the response status should be 401
    When user tries to log in with password "User@123"
    Then the response status should be 200
    And the message should be "Login successful"
    When the new token is used to list purchases
    Then the response status should be 200
    And the earlier purchase should be listed
