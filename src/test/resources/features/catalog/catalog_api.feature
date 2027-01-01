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

  @CP-API-08
  Scenario: An Admin token cannot be used to get the Buy Plant data
    Given a plant with stock 10 exists in the catalog
    And I am logged in to the Admin API as admin
    When I request the buy page data of that catalog plant
    Then the response status should be 403
    And the message should be "You do not have permission to access this resource"

  @CP-API-09
  Scenario: A Client buys a plant with a valid quantity
    Given a plant with price "40.00" and stock 40 exists in the catalog
    And I am logged in to the Client API as user
    When I buy 2 of that catalog plant
    Then the response status should be 201
    And the message should be "Purchase completed successfully."
    And the catalog purchase should have quantity 2 and total price 80.00

  # BUG-CP-01: the stock is not reduced after a purchase, so this scenario is expected to FAIL
  @CP-API-09 @known-bug @BUG-CP-01
  Scenario: A purchase reduces the plant's stock
    Given a plant with price "40.00" and stock 40 exists in the catalog
    And I am logged in to the Client API as user
    When I buy 2 of that catalog plant
    Then the response status should be 201
    And the available stock of that catalog plant should be 38

  # BUG-CP-01: the stock stays at 4 after buying all 4, so this scenario is expected to FAIL
  @CP-API-10 @known-bug @BUG-CP-01
  Scenario: Buying all the remaining stock makes the plant out of stock
    Given a plant with stock 4 exists in the catalog
    And I am logged in to the Client API as user
    When I buy 4 of that catalog plant
    Then the response status should be 201
    When I request the catalog details of that plant
    Then the catalog details should show that plant with the stock label "Out of Stock"
    And the catalog details should show that the plant cannot be bought

  @CP-API-11
  Scenario: Reject a purchase above the available stock
    Given a plant with stock 4 exists in the catalog
    And I am logged in to the Client API as user
    When I buy 5 of that catalog plant
    Then the response status should be 400
    And the error for "quantity" should be "Only 4 items available in stock"
    And the available stock of that catalog plant should be 4

  @CP-API-12
  Scenario: Reject a purchase with quantity 0
    Given a plant with stock 40 exists in the catalog
    And I am logged in to the Client API as user
    When I buy 0 of that catalog plant
    Then the response status should be 400
    And the error for "quantity" should be "Quantity must be greater than 0"

  @CP-API-13
  Scenario: Reject a purchase of an out-of-stock plant
    Given a plant with stock 0 exists in the catalog
    And I am logged in to the Client API as user
    When I buy 1 of that catalog plant
    Then the response status should be 409
    And the message should be "This plant is out of stock"

  @CP-API-14
  Scenario: Reject a purchase without a token
    Given a plant with stock 40 exists in the catalog
    When I buy 1 of that catalog plant without a token
    Then the response status should be 401
    And the message should be "Authentication required"

  # The plant ID is a field of the request body, so an unknown plant is a validation error (400, SRS 4.6)
  @CP-API-15
  Scenario: Reject a purchase of a plant that does not exist
    Given I am logged in to the Client API as user
    When I buy 1 of the catalog plant with id 999
    Then the response status should be 400
    And the error for "plantId" should be "Plant not found"
