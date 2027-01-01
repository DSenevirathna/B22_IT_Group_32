@cp @ui
Feature: Plant Catalog pages

  # Scenarios without a login step are done as a Guest

  @CP-UI-01
  Scenario: The catalog page shows 12 plants sorted by name by default
    Given 13 new plants exist in the catalog
    When I open the Plant Catalog page
    Then the catalog page should show 12 plants
    And the plants on the catalog page should be in A-Z order by name
    And each plant on the catalog page should show its name, category, price, stock badge and Buy button

  @CP-UI-02
  Scenario: Search the catalog page by part of a name in a different case
    Given a Boston Fern and a Peace Lily exist in the catalog
    When I open the Plant Catalog page
    And I search the catalog page for "fERN"
    Then the catalog page should show the Boston Fern
    And every plant name on the catalog page should contain "fern"

  @CP-UI-03
  Scenario: Filtering by a main category shows the plants of all its sub-categories
    Given a catalog main category has a plant in each of its two sub-categories
    And another catalog main category also has a plant
    When I open the Plant Catalog page
    And I filter the catalog page by the first main category
    Then the catalog page should show only the plants of the first main category

  @CP-UI-04
  Scenario: Sort the catalog page by price from high to low
    Given plants with prices "30.00", "1200.00" and "4.50" exist in the catalog
    When I open the Plant Catalog page
    And I sort the catalog page by "Price (high to low)"
    Then the plants on the catalog page should be ordered from the highest to the lowest price

  @CP-UI-05
  Scenario: A search without a match shows a message
    Given a plant with stock 10 exists in the catalog
    When I open the Plant Catalog page
    And I search the catalog page for "xyz123"
    Then I should see the text "No plants found"
    And the catalog page should show 0 plants

  # BUG-CP-02: the page shows "In Stock" and an enabled Buy button, so this scenario is expected to FAIL
  @CP-UI-06 @known-bug @BUG-CP-02
  Scenario: An out-of-stock plant has a red badge and cannot be bought
    Given a plant with stock 0 exists in the catalog
    When I open the Plant Catalog page
    And I search the catalog page for that plant
    Then that plant on the catalog page should have a red badge with the text "Out of Stock"
    And the Buy button of that plant on the catalog page should be disabled

  @CP-UI-07
  Scenario: A plant with stock 4 has an orange badge with the number left
    Given a plant with stock 4 exists in the catalog
    When I open the Plant Catalog page
    And I search the catalog page for that plant
    Then that plant on the catalog page should have an orange badge with the text "Only 4 left"
    And the Buy button of that plant on the catalog page should be enabled

  @CP-UI-08
  Scenario: A plant with stock 5 has a green badge without the number
    Given a plant with stock 5 exists in the catalog
    When I open the Plant Catalog page
    And I search the catalog page for that plant
    Then that plant on the catalog page should have a green badge with the text "In Stock"
    And the Buy button of that plant on the catalog page should be enabled

  @CP-UI-09
  Scenario: A Guest who clicks Buy logs in first and returns to the buy page
    Given a plant with stock 10 exists in the catalog
    When I open the Plant Catalog page
    And I search the catalog page for that plant
    And I click Buy for that plant on the catalog page
    Then the catalog should send me to the Client login page
    When I log in as a Client on the login page opened by the catalog
    Then I should be on the buy page of that catalog plant

  @CP-UI-10
  Scenario: Clicking a plant name opens its details page
    Given a plant with price "18.50" and stock 4 exists in a known catalog category
    When I open the Plant Catalog page
    And I search the catalog page for that plant
    And I click the name of that plant on the catalog page
    Then the catalog details page should show that plant with price "18.50" and stock badge "Only 4 left"
    And the catalog details page should show the Buy button and the "Back to Catalog" link

  @CP-UI-11
  Scenario: The details page of an unknown plant shows a message
    When I open the catalog details page of the plant with id 999
    Then I should see the text "Plant not found"
    And the catalog details page should not show any plant details

  @CP-UI-12
  Scenario: The total price on the buy page follows the quantity
    Given a plant with price "40.00" and stock 10 exists in the catalog
    And I am logged in to the Client App to buy from the catalog
    When I open the buy page of that catalog plant
    Then the catalog buy page should show quantity 1 and total price "40.00"
    When I enter the quantity 3 on the catalog buy page
    Then the catalog buy page should show quantity 3 and total price "120.00"

  @CP-UI-13
  Scenario: The buy page rejects a quantity above the available stock
    Given a plant with stock 4 exists in the catalog
    And I am logged in to the Client App to buy from the catalog
    When I open the buy page of that catalog plant
    And I enter the quantity 5 on the catalog buy page
    And I confirm the purchase on the catalog buy page
    Then the quantity error on the catalog buy page should be "Only 4 items available in stock"
    And I should be on the buy page of that catalog plant

  @CP-UI-14
  Scenario: An out-of-stock plant cannot be bought on the buy page
    Given a plant with stock 0 exists in the catalog
    And I am logged in to the Client App to buy from the catalog
    When I open the buy page of that catalog plant
    Then I should see the text "This plant is out of stock"
    And the Confirm Purchase button on the catalog buy page should be disabled

  @CP-UI-15
  Scenario: A Client buys a plant on the buy page
    Given a plant with price "40.00" and stock 10 exists in the catalog
    And I am logged in to the Client App to buy from the catalog
    When I open the buy page of that catalog plant
    And I enter the quantity 2 on the catalog buy page
    And I confirm the purchase on the catalog buy page
    Then the catalog purchase should take me to My Purchases
    And I should see the text "Purchase completed successfully."
    And My Purchases should list that catalog plant with quantity 2 and total price "80.00"

  # BUG-CP-03: the total is one item short from quantity 10 (450.00 here), so this scenario is expected to FAIL
  @CP-UI-16 @known-bug @BUG-CP-03
  Scenario: The total price on the buy page is correct for quantity 10
    Given a plant with price "50.00" and stock 20 exists in the catalog
    And I am logged in to the Client App to buy from the catalog
    When I open the buy page of that catalog plant
    And I enter the quantity 9 on the catalog buy page
    Then the catalog buy page should show quantity 9 and total price "450.00"
    When I enter the quantity 10 on the catalog buy page
    Then the catalog buy page should show quantity 10 and total price "500.00"

  # BUG-CP-04: the page shows "Quantity must be at least 1", so this scenario is expected to FAIL
  @CP-UI-17 @known-bug @BUG-CP-04
  Scenario: The buy page rejects quantity 0 with the correct message
    Given a plant with stock 10 exists in the catalog
    And I am logged in to the Client App to buy from the catalog
    When I open the buy page of that catalog plant
    And I enter the quantity 0 on the catalog buy page
    And I confirm the purchase on the catalog buy page
    Then I should be on the buy page of that catalog plant
    And the quantity error on the catalog buy page should be "Quantity must be greater than 0"
