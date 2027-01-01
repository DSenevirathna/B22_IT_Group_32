@um @api
Feature: My Purchases API

  # BUG-UM-01: other clients' purchases are returned, so this is expected to FAIL
  @UM-API-12 @known-bug
  Scenario: A client sees only their own purchases
    Given two new clients have each bought one plant
    When the second client requests their purchases
    Then the response status should be 200
    And only the second client's own purchase should be returned

  @extra
  Scenario: A guest cannot read purchases
    When I request My Purchases without a token
    Then the response status should be 401