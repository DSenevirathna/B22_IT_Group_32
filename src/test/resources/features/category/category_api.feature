@cm @api
Feature: Category Management API

  Background:
    Given I am logged in to the Admin API as admin

  @CM-API-01
  Scenario Outline: A page after the last page returns an empty list
    When I list categories with page <page> and size 10
    Then the response status should be 200
    And the category list in the response should be empty
    Examples:
      | page      |
      | 999       |
      | 214748365 |

  # BUG-CM-04: a very large page number returns 500, so this scenario is expected to FAIL
  @CM-API-01 @known-bug @BUG-CM-04
  Scenario Outline: A very large page number returns an empty list
    When I list categories with page <page> and size 10
    Then the response status should be 200
    And the category list in the response should be empty
    Examples:
      | page       |
      | 214748366  |
      | 2147483647 |

  @CM-API-13
  Scenario: Reject a name made only of normal spaces
    Given a main category exists for my categories
    When I create a sub-category whose name is three normal spaces
    Then the response status should be 400
    And the error for "name" should be "Category name is required"

  # BUG-CM-05: the API accepts non-breaking spaces, so this scenario is expected to FAIL.
  # A new parent is used so that a blank category left by an earlier test cannot
  # turn the result into 409 "Category name already exists".
  @CM-API-13 @known-bug @BUG-CM-05
  Scenario: Reject a name made only of non-breaking spaces
    Given a main category exists for my categories
    When I create a sub-category whose name is three non-breaking spaces
    Then the response status should be 400
    And the error for "name" should be "Category name is required"

  # ---- Task 1 test cases ----
  # A letter such as A stands for a category whose unique name ends with that letter.

  @CM-API-01
  Scenario: List categories with the default page, size and sort
    Given at least 11 categories exist
    When I list categories without any parameters
    Then the response status should be 200
    And the response should be page 1 with 10 categories in ascending ID order

  @CM-API-02
  Scenario: Search categories by part of the name, ignoring case
    Given these categories exist:
      | name | parent |
      | C    |        |
      | A    |        |
      | D    | C      |
      | B    | A      |
    When I search categories by part of their name in lower case
    Then the response status should be 200
    And the response should list the categories "C, A, D, B" in this order

  @CM-API-03
  Scenario: Filter categories by parent
    Given these categories exist:
      | name | parent |
      | C    |        |
      | A    |        |
      | D    | C      |
      | B    | A      |
    When I list the categories whose parent is A
    Then the response status should be 200
    And the response should list the categories "B" in this order

  @CM-API-04
  Scenario: A search without matches returns an empty list
    When I search categories for "zzzzzz"
    Then the response status should be 200
    And the category list in the response should be empty
    And the pagination should show page 1 of size 10 with 0 elements and 0 pages

  @CM-API-05
  Scenario: Sort categories by name ascending
    Given these categories exist:
      | name | parent |
      | C    |        |
      | A    |        |
      | D    | C      |
      | B    | A      |
    When I list my categories sorted by name asc
    Then the response status should be 200
    And the response should list the categories "A, B, C, D" in this order

  @CM-API-06
  Scenario: Get only main categories
    Given these categories exist:
      | name | parent |
      | A    |        |
      | B    | A      |
    When I request all main categories
    Then the response status should be 200
    And only main categories should be returned, including A but not B

  @CM-API-07
  Scenario: Get only sub-categories
    Given these categories exist:
      | name | parent |
      | A    |        |
      | B    | A      |
    When I request all sub-categories
    Then the response status should be 200
    And only sub-categories should be returned, including B but not A

  @CM-API-08
  Scenario: Reject an empty category name
    When I create a main category named ""
    Then the response status should be 400
    And the error for "name" should be "Category name is required"

  @CM-API-09
  Scenario: Reject a category name shorter than 3 characters
    When I create a main category named "ab"
    Then the response status should be 400
    And the error for "name" should be "Category name must be between 3 and 10 characters"

  @CM-API-10
  Scenario: Reject a duplicate name under the same parent, ignoring case
    Given these categories exist:
      | name | parent |
      | A    |        |
      | B    | A      |
    When I create a category with the name of B in lower case under the parent A
    Then the response status should be 409
    And the error for "name" should be "Category name already exists"

  # SRS 6.3.2 lists "Parent category not found" as a validation rule, and SRS 4.6 gives
  # validation failures the status 400 (404 is for a requested record that does not exist).
  @CM-API-11
  Scenario: Reject a parent category that does not exist
    When I create a category under the unknown parent ID 999999
    Then the response status should be 400
    And the error for "parentId" should be "Parent category not found"

  @CM-API-12
  Scenario: Reject a sub-category as the parent
    Given these categories exist:
      | name | parent |
      | A    |        |
      | B    | A      |
    When I create a category under the parent B
    Then the response status should be 400
    And the error for "parentId" should be "Parent category must be a main category"

  @CM-API-13
  Scenario: Spaces around a category name are removed
    When I create a main category with a space before and after its name
    Then the response status should be 201
    And the category should be saved without the spaces

  @CM-API-14
  Scenario: Get a category that does not exist
    When I request the category with the ID 999999
    Then the response status should be 404
    And the message should be "Category not found"

  @CM-API-15
  Scenario Outline: A category with sub-categories cannot be deleted
    Given a main category exists for my categories
    And my main category has <count> sub-categories
    When I delete the category that is in use
    Then the response status should be 409
    And the message should be "Category cannot be deleted because it has <used by>."
    And the category that is in use should still exist
    Examples:
      | count | used by          |
      | 1     | 1 sub-category   |
      | 2     | 2 sub-categories |

  @CM-API-15
  Scenario Outline: A category with plants cannot be deleted
    Given a main category exists for my categories
    And a sub-category of my main category has <count> plants
    When I delete the category that is in use
    Then the response status should be 409
    And the message should be "Category cannot be deleted because it has <used by>."
    And the category that is in use should still exist
    Examples:
      | count | used by  |
      | 1     | 1 plant  |
      | 2     | 2 plants |
