@cp @api
Feature: Plant Catalog API

  @CP-API-01
  Scenario: The catalog shows 12 plants sorted by name by default
    Given 13 new plants exist in the catalog
    When I request the catalog without any parameters
    Then the response status should be 200
    And the message should be "Plants retrieved successfully"
    And the catalog response should have page size 12 and contain 12 plants
    And the catalog plants should be in A-Z order by name

  @CP-API-02
  Scenario: Search the catalog by part of a name in a different case
    Given a plant with a unique Peace Lily name exists in the catalog
    When I search the catalog API for part of that name in upper case
    Then the response status should be 200
    And the message should be "Plants retrieved successfully"
    And only that plant should be returned by the catalog

  @CP-API-03
  Scenario: Filtering by a main category returns the plants of all its sub-categories
    Given a catalog main category has a plant in each of its two sub-categories
    And another catalog main category also has a plant
    When I filter the catalog API by the first main category
    Then the response status should be 200
    And only the plants of the first main category should be returned by the catalog

  @CP-API-04
  Scenario: Reject a sort field that is not allowed
    When I sort the catalog API by "quantity"
    Then the response status should be 400
    And the message should be "Invalid sortBy value. Allowed: name, price"

  @CP-API-05
  Scenario: Plant details show the exact stock when the stock is 4
    Given a plant with stock 4 exists in the catalog
    When I request the catalog details of that plant
    Then the response status should be 200
    And the catalog details should show that plant with the stock label "Only 4 left"
    And the catalog details should show the available quantity 4

  @CP-API-06
  Scenario: Plant details hide the stock quantity when the stock is 5
    Given a plant with stock 5 exists in the catalog
    When I request the catalog details of that plant
    Then the response status should be 200
    And the catalog details should show that plant with the stock label "In Stock"
    And the catalog details should not show the available quantity

  @CP-API-07
  Scenario: Plant details of an unknown plant return not found
    When I request the catalog details of the plant with id 999
    Then the response status should be 404
    And the message should be "Plant not found"
