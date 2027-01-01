@pm @api
Feature: Plant Management API

  Background:
    Given I am logged in to the Admin API as admin

  @pm-original @PM-API-01
  Scenario: Create a plant with valid data
    When I create a plant with a unique name, price "12.5" and quantity "10"
    Then the response status should be 201
    And the message should be "Plant created successfully"
    And the saved plant should match the submitted details

  @pm-original
  Scenario Outline: Reject an invalid plant name
    When I create a plant named "<name>" with price "12.5" and quantity "10"
    Then the response status should be 400
    And the error for "name" should be "<message>"
    @PM-API-03
    Examples: Name below the minimum
      | name                       | message                                        |
      | ab                         | Plant name must be between 3 and 25 characters |

    @PM-API-04
    Examples: Name above the maximum
      | name                       | message                                        |
      | Abcdefghijklmnopqrstuvwxyz | Plant name must be between 3 and 25 characters |

  @pm-original
  Scenario Outline: Reject an invalid price
    When I create a plant with a unique name, price "<price>" and quantity "10"
    Then the response status should be 400
    And the error for "price" should be "<message>"
    @PM-API-08
    Examples: Price above the maximum
      | price    | message                                 |
      | 10000.01 | Price cannot exceed 10000.00            |

    @PM-API-09
    Examples: Too many decimal places
      | price    | message                                 |
      | 5.123    | Price can have at most 2 decimal places |

  # BUG-PM-03: the API accepts price 0, so this scenario is expected to FAIL
  @PM-API-16 @known-bug @BUG-PM-03
  Scenario: Reject price 0
    When I create a plant with a unique name, price "0" and quantity "10"
    Then the response status should be 400
    And the error for "price" should be "Price must be greater than 0"

  @pm-original @PM-API-05
  Scenario: Reject a duplicate plant name in a different case
    Given a plant with a unique name exists
    When I create another plant with the same name in upper case
    Then the response status should be 409
    And the error for "name" should be "Plant name already exists"
    And the original plant should be unchanged

  @pm-original @PM-API-10
  Scenario: Reject a plant in a main category
    When I create a plant in a main category
    Then the response status should be 400
    And the message should be "Validation failed"

  @pm-original @PM-API-11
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

  @pm-original @PM-API-15
  Scenario: Page size above the maximum is rejected
    When I list plants with page size 101
    Then the response status should be 400
    And the message should be "Size must be between 1 and 100"

  @pm-added @pm-original @PM-API-02
  Scenario: Reject a whitespace-only plant name
    When I create a plant named "   " with price "12.5" and quantity "10"
    Then the response status should be 400
    And the plant response success flag should be false
    And the error for "name" should be "Plant name is required"

  @pm-added @pm-original @PM-API-06
  Scenario: Reject text in the price
    When I submit the following plant JSON
      """
      {"name":"{fixtureName}","categoryId":{subCategoryId},"price":"abc","quantity":10}
      """
    Then the response status should be 400
    And the plant response success flag should be false
    And the error for "price" should be "Price must be a number"

  @pm-added @pm-original @PM-API-07
  Scenario: Report all required fields for an empty plant object
    When I submit the following plant JSON
      """
      {}
      """
    Then the response status should be 400
    And the plant response success flag should be false
    And the message should be "Validation failed"
    And the error for "name" should be "Plant name is required"
    And the error for "price" should be "Price is required"
    And the error for "quantity" should be "Quantity is required"
    And the error for "categoryId" should be "Category is required"

  @pm-added @pm-original @PM-API-12
  Scenario: Updating quantity does not conflict with the plant's own name
    Given an owned plant fixture exists
    When I update only the quantity of the owned plant to 20
    Then the response status should be 200
    And the plant response success flag should be true
    And the message should be "Plant updated successfully"
    And the owned plant should still have its original name and quantity 20

  @pm-added @pm-original @PM-API-13
  Scenario: A plant with a recorded sale cannot be deleted
    Given an owned plant fixture exists
    And the owned plant fixture has a recorded sale
    When I request deletion of the owned plant
    Then the response status should be 409
    And the plant response success flag should be false
    And the message should be "Plant cannot be deleted because it has sales records."
    And the owned plant should still be retrievable

  @pm-added @pm-original @PM-API-14
  Scenario: An edit cannot use another plant's name
    Given an owned plant fixture exists
    When I rename the owned plant to the name of another fixture
    Then the response status should be 409
    And the plant response success flag should be false
    And the message should be "Validation failed"
    And the error for "name" should be "Plant name already exists"
    And the owned plant should still have its original name and quantity 10

  @pm-added @pm-optional @PM-API-18
  Scenario: Accept the maximum price
    When I create a plant with a unique name, price "10000.00" and quantity "10"
    Then the response status should be 201
    And the created plant should have stored price "10000.00" and quantity 10

  @pm-added @pm-optional @PM-API-24
  Scenario: Accept a twenty-five-character plant name
    When I create a valid plant with a name of exactly 25 characters
    Then the response status should be 201
    And the created plant should have the exact fixture name in storage