@sm @api
Feature: Sales Management API

  Background:
    Given I am logged in to the Admin API as admin

  @SM-API-01
  Scenario: Selling part of the available stock reduces the stock
    Given a plant for sale with price "100.00" and stock 10
    When I sell 2 units of the plant for sale
    Then the response status should be 201
    And the message should be "Sale completed successfully"
    And the sale should be recorded for "Admin" with quantity 2, unit price "100.00" and total price "200.00"
    And the remaining stock of the plant for sale should be 8

  @SM-API-02
  Scenario: Selling exactly the available stock leaves no stock
    Given a plant for sale with price "50.00" and stock 3
    When I sell 3 units of the plant for sale
    Then the response status should be 201
    And the message should be "Sale completed successfully"
    And the sale should be recorded for "Admin" with quantity 3, unit price "50.00" and total price "150.00"
    And the remaining stock of the plant for sale should be 0

  @SM-API-03
  Scenario: Reject a quantity one above the available stock
    Given a plant for sale with price "50.00" and stock 3
    When I sell 4 units of the plant for sale
    Then the response status should be 400
    And the sales API should report a failure
    And the error for "quantity" should be "Only 3 items available in stock"
    And the remaining stock of the plant for sale should be 3

  @SM-API-04
  Scenario: Reject quantity 0
    Given a plant for sale with price "100.00" and stock 10
    When I sell 0 units of the plant for sale
    Then the response status should be 400
    And the error for "quantity" should be "Quantity must be greater than 0"
    And the plant for sale should have no sales

  # BUG-SM-04: the API answers 500 when quantity is written twice, so this scenario is expected to FAIL
  @SM-API-04 @known-bug
  Scenario: Reject a sale with the quantity written twice
    Given a plant for sale with price "100.00" and stock 10
    When I sell the plant for sale with the quantity written twice
    Then the plant for sale should have no sales
    And the response status should be 400

  @SM-API-05
  Scenario: Reject a decimal quantity
    Given a plant for sale with price "100.00" and stock 10
    When I try to sell a decimal quantity of 2.5 of the plant for sale
    Then the response status should be 400
    And the sales API should report a failure
    And the error for "quantity" should be "Quantity must be a whole number"

  @SM-API-06
  Scenario: The sold date filter finds a sale by its Sri Lanka date
    Given a plant for sale with price "100.00" and stock 10
    And 1 unit of the plant for sale has already been sold
    When I list the sales made on the Sri Lanka date of that sale
    Then the response status should be 200
    And the sales API should report a success
    And the message should be "Sales retrieved successfully"
    And that sale should be in the sales list with its sold date in UTC
    And that sale should not be listed for the day before or the day after

  # BUG-SM-API-06: the API answers 500 for 29 February, so this scenario is expected to FAIL
  @SM-API-06 @known-bug
  Scenario: The sold date filter accepts 29 February of a leap year
    When I list the sales sold from "2024-02-29"
    Then the response status should be 200
    And the sales API should report a success
    And the message should be "Sales retrieved successfully"

  @SM-API-07
  Scenario: Reject a sale without a plant
    When I try to sell 1 unit without naming a plant
    Then the response status should be 400
    And the sales API should report a failure
    And the error for "plantId" should be "Plant is required"

  @SM-API-08
  Scenario: Reject a plant ID that is not a number
    When I try to sell 1 unit of the plant with the ID "abc"
    Then the response status should be 400
    And the sales API should report a failure
    And the error for "plantId" should be "Plant must be a valid plant ID"

  @SM-API-09
  Scenario: Reject a plant ID that does not exist
    When I try to sell 1 unit of the plant with the ID "9999"
    Then the response status should be 400
    And the sales API should report a failure
    And the error for "plantId" should be "Plant not found"

  @SM-API-10
  Scenario: Reject a sale of a plant that is out of stock
    Given a plant for sale with price "100.00" and stock 0
    When I sell 1 unit of the plant for sale
    Then the response status should be 409
    And the sales API should report a failure
    And the message should be "This plant is out of stock"
    And the remaining stock of the plant for sale should be 0

  @SM-API-11
  Scenario: A sale keeps its price after the plant price changes
    Given a plant for sale with price "100.00" and stock 10
    And 2 units of the plant for sale have already been sold
    And the price of the plant for sale has since changed to "150.00"
    When I search the sales for the plant for sale
    Then the response status should be 200
    And the sales API should report a success
    And the message should be "Sales retrieved successfully"
    And that sale should still have unit price "100.00" and total price "200.00"

  @SM-API-12
  Scenario: Deleting a sale returns its quantity to stock
    Given a plant for sale with price "100.00" and stock 10
    And 2 units of the plant for sale have already been sold
    When I delete that sale
    Then the response status should be 200
    And the sales API should report a success
    And the message should be "Sale deleted successfully"
    And the response should contain no sale data
    And the remaining stock of the plant for sale should be 10
    And the plant for sale should have no sales

  @SM-API-13
  Scenario: A sale cannot be deleted twice
    Given a plant for sale with price "100.00" and stock 10
    And 2 units of the plant for sale have already been sold
    And that sale has already been deleted
    When I delete that sale
    Then the response status should be 404
    And the sales API should report a failure
    And the message should be "Sale not found"
    And the remaining stock of the plant for sale should be 10

  @SM-API-14
  Scenario: Reject a sold date range that ends before it starts
    When I list the sales sold from "2026-11-25" to "2026-11-20"
    Then the response status should be 400
    And the sales API should report a failure
    And the message should be "soldFrom must be on or before soldTo"

  @SM-API-15
  Scenario: The dashboard counts plants with stock below 5, including 0, as low stock
    Given the current dashboard summary is known
    And these plants are for sale:
      | plant       | price  | stock |
      | Peace Lily  | 100.00 | 10    |
      | Snake Plant | 50.00  | 3     |
      | Calathea    | 75.00  | 0     |
      | Pothos      | 20.00  | 5     |
    When I request the dashboard summary
    Then the response status should be 200
    And the sales API should report a success
    And the message should be "Dashboard summary retrieved successfully"
    And the dashboard should count 4 more plants and 2 more plants with low stock
