Feature: Category Management API
  Admin API for listing, searching, creating and deleting plant categories.
  Expected messages and status codes follow SRS v2.2 sections 4.5-4.8 and 6.3.

  Background:
    Given I am logged in to the Admin API as admin

  @cm @api @CM-API-01
  Scenario: Category list uses the default page size and ID ascending order
    When I request the category list with no parameters
    Then the response status should be 200
    And the message should be "Categories retrieved successfully"
    And the category list should have at most 10 records
    And the category list should be sorted by ID ascending

  @cm @api @CM-API-02
  Scenario: Search finds categories by part of the name, ignoring case
    Given a main category with a unique name exists
    When I search categories for part of that name in upper case
    Then the response status should be 200
    And every category in the list should have a name containing the search text, ignoring case
    And the category list should contain the created category

  @cm @api @CM-API-03
  Scenario: Filtering by parent returns only that parent's sub-categories
    Given a main category with 2 sub-categories exists
    When I filter categories by that main category
    Then the response status should be 200
    And the category list should contain only the 2 sub-categories of that main category

  @cm @api @CM-API-04
  Scenario: Search with no matching name returns an empty list
    When I search categories for "zzzzzz"
    Then the response status should be 200
    And the category list should be empty

  @cm @api @CM-API-05
  Scenario: Categories can be sorted by name in ascending order
    Given 3 main categories sharing a unique search token exist, created out of name order
    When I search categories for that token sorted by name ascending
    Then the response status should be 200
    And the category names should be in the order "Aq", "Bq", "Cq" followed by the token

  @cm @api @CM-API-06
  Scenario: The main category list contains main categories only
    Given a sub-category exists
    When I request the main category list
    Then the response status should be 200
    And the list should contain that main category but not its sub-category

  @cm @api @CM-API-07
  Scenario: The sub-category list contains sub-categories only
    Given a sub-category exists
    When I request the sub-category list
    Then the response status should be 200
    And the list should contain that sub-category but not its main category

  @cm @api @CM-API-08
  Scenario: Creating a category with an empty name is rejected
    When I create a category named "" with no parent
    Then the response status should be 400
    And the message should be "Validation failed"
    And the error for "name" should be "Category name is required"

  @cm @api @CM-API-09
  Scenario: Creating a category with a 2-character name is rejected
    When I create a category named "ab" with no parent
    Then the response status should be 400
    And the error for "name" should be "Category name must be between 3 and 10 characters"

  @cm @api @CM-API-10
  Scenario: Creating a duplicate name under the same parent in different case is rejected
    Given a main category with a unique name exists
    When I create a main category with the same name in different case
    Then the response status should be 409
    And the error for "name" should be "Category name already exists"

  # SRS 6.3.2 lists "Parent category not found" as a field validation rule, and 4.7 says
  # validation errors come back as 400 with one message per field in "errors".
  @cm @api @CM-API-11
  Scenario: A parent category that does not exist is rejected
    When I create a category with a unique name under parent ID 999999
    Then the response status should be 400
    And the error for "parentId" should be "Parent category not found"

  @cm @api @CM-API-12
  Scenario: A sub-category cannot be used as a parent
    Given a sub-category exists
    When I create a category named "Miniature" under that sub-category
    Then the response status should be 400
    And the error for "parentId" should be "Parent category must be a main category"

  @cm @api @CM-API-13
  Scenario: Leading and trailing spaces are trimmed before the name is validated and saved
    When I create a main category with a unique 10-character name surrounded by spaces
    Then the response status should be 201
    And the message should be "Category created successfully"
    And the created category name should be the name without spaces

  @cm @api @CM-API-14
  Scenario: Requesting a category that does not exist returns Category not found
    When I request the category with ID 999999
    Then the response status should be 404
    And the message should be "Category not found"

  @cm @api @CM-API-15
  Scenario: A category with a sub-category cannot be deleted
    Given a main category with 1 sub-category exists
    When I delete that main category
    Then the response status should be 409
    And the message should be "Category cannot be deleted because it has 1 sub-category."

  @cm @api @CM-API-15
  Scenario: A category with a plant cannot be deleted
    Given a sub-category with 1 plant exists
    When I delete that sub-category
    Then the response status should be 409
    And the message should be "Category cannot be deleted because it has 1 plant."
