@pm @api
Feature: Plant Management API

  Background:
    Given I am logged in to the Admin API as admin

  @PM-API-01
  Scenario: Create a plant with valid data
    When I create a plant with a unique name, price "12.5" and quantity "10"
    Then the response status should be 201
    And the message should be "Plant created successfully"
    And the saved plant should match the submitted details

  @PM-API-03 @PM-API-04
  Scenario Outline: Reject an invalid plant name
    When I create a plant named "<name>" with price "12.5" and quantity "10"
    Then the response status should be 400
    And the error for "name" should be "<message>"
    Examples:
      | name                       | message                                        |
      | ab                         | Plant name must be between 3 and 25 characters |
      | Abcdefghijklmnopqrstuvwxyz | Plant name must be between 3 and 25 characters |

  @PM-API-08 @PM-API-09
  Scenario Outline: Reject an invalid price
    When I create a plant with a unique name, price "<price>" and quantity "10"
    Then the response status should be 400
    And the error for "price" should be "<message>"
    Examples:
      | price    | message                                 |
      | 10000.01 | Price cannot exceed 10000.00            |
      | 5.123    | Price can have at most 2 decimal places |

  # BUG-PM-03: the API accepts price 0, so this scenario is expected to FAIL
  @PM-API-16 @known-bug @BUG-PM-03
  Scenario: Reject price 0
    When I create a plant with a unique name, price "0" and quantity "10"
    Then the response status should be 400
    And the error for "price" should be "Price must be greater than 0"

  @PM-API-05
  Scenario: Reject a duplicate plant name in a different case
    Given a plant with a unique name exists
    When I create another plant with the same name in upper case
    Then the response status should be 409
    And the error for "name" should be "Plant name already exists"
    And the original plant should be unchanged

  @PM-API-10
  Scenario: Reject a plant in a main category
    When I create a plant in a main category
    Then the response status should be 400
    And the message should be "Validation failed"

  @PM-API-11 @PM-API-12
  Scenario: Edit a plant keeping its own name
    Given a plant with a unique name exists
    When I change the price of that plant to "15.00" keeping the same name
    Then the response status should be 200
    And the message should be "Plant updated successfully"
    And the saved price should change while the other plant details stay the same

  @PM-API-41 @known-bug @BUG-PM-02
  Scenario: Editing a plant with a very large quantity gives a meaningful result
    Given a plant with a unique name exists
    When I update that plant with quantity "4444444444"
    Then the quantity should be saved exactly or rejected with a quantity field error

  @extra
  Scenario: Unknown plant returns not found
    Given a test plant has been deleted
    When I request that deleted plant
    Then the response status should be 404
    And the message should be "Plant not found"

  @PM-API-15
  Scenario: Page size above the maximum is rejected
    When I list plants with page size 101
    Then the response status should be 400
    And the message should be "Size must be between 1 and 100"