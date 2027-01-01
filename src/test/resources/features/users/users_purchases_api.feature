@um @api
Feature: My Purchases API rules

  @UM-API-13
  Scenario: A guest cannot read My Purchases
    When a guest calls "GET" on "/api/client/purchases"
    Then the response status should be 401
    And the message should be "Authentication required"

  @UM-API-13
  Scenario: An invalid token is rejected
    When My Purchases is requested with token "invalidtoken123"
    Then the response status should be 401
    And the message should be "Invalid or expired token"

  @UM-API-13
  Scenario: The Admin cannot read My Purchases
    Given I am logged in to the Admin API as admin
    When My Purchases is requested with the logged-in token
    Then the response status should be 403
    And the message should be "You do not have permission to access this resource"

  @UM-API-14
  Scenario Outline: Purchases can be sorted
    Given I am logged in to the Client API as user
    And the client has three different purchases
    When purchases are sorted by "<field>" "<direction>"
    Then the response status should be 200
    And the purchases should be ordered by "<field>" "<direction>"
    Examples:
      | field      | direction |
      | plantName  | asc       |
      | quantity   | desc      |
      | totalPrice | asc       |

  @UM-API-14
  Scenario Outline: Invalid purchase list parameters are rejected
    Given I am logged in to the Client API as user
    When purchases are requested with "<name>" set to "<value>"
    Then the response status should be 400
    And the user list error should start with "<message>"
    Examples:
      | name   | value | message                        |
      | sortBy | abc   | Invalid sortBy value. Allowed: |
      | page   | 0     | Page must be 1 or greater      |

  @UM-API-15
  Scenario: A price change does not alter earlier purchases
    Given I am logged in to the Client API as user
    And the client bought 2 of a plant priced 10
    When the admin changes that plant's price to 15
    Then the response status should be 200
    And the first purchase should show unit price 10 and total 20
    When the client buys 1 more of that plant
    Then the second purchase should show unit price 15 and total 15
