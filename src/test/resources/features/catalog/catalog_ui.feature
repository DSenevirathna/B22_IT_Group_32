@cp @ui
Feature: Plant Catalog pages

  # No login step: these pages are opened as a Guest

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
