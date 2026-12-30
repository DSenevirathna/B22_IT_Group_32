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
  @CM-API-01 @known-bug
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
  @CM-API-13 @known-bug
  Scenario: Reject a name made only of non-breaking spaces
    Given a main category exists for my categories
    When I create a sub-category whose name is three non-breaking spaces
    Then the response status should be 400
    And the error for "name" should be "Category name is required"
