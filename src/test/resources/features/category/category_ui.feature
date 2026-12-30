@cm @ui
Feature: Category Management UI

  Background:
    Given I am logged in to the Admin App as admin

  # BUG-CM-01: Reset leaves the old text in the search box, so this scenario is expected to FAIL
  @CM-UI-02 @known-bug
  Scenario: Reset clears the search box, the filter and the sort
    Given two categories exist for the category UI tests
    When I open the category list
    And I sort the category list by name
    And I search the category list for the new category
    And I reset the category list
    Then all categories should be listed from page 1 in ID order
    And the category search box should be empty

  @CM-UI-14
  Scenario Outline: An unknown or non-numeric ID in the Edit URL shows Category not found
    When I open the Edit Category page for the ID "<id>"
    Then Category not found should be shown with a Back to Categories button instead of the form
    Examples:
      | id     |
      | 999999 |
      | abc    |
      | 0      |
      | -1     |
      | 1.5    |

  # BUG-CM-02: a very large ID shows "Invalid value for parameter 'id'", so this scenario is expected to FAIL
  @CM-UI-14 @known-bug
  Scenario: A very large ID in the Edit URL shows Category not found
    When I open the Edit Category page for the ID "99999999999999999999"
    Then Category not found should be shown with a Back to Categories button instead of the form

  # BUG-CM-03: the deleted category stays in the filter until a refresh, so this scenario is expected to FAIL
  @CM-UI-15 @known-bug
  Scenario: A deleted main category is removed from the Parent category filter
    Given a main category exists for the category UI tests
    When I open the category list
    Then the Parent category filter should list the new category
    When I delete the new category from the list
    Then I should see the text "Category deleted successfully"
    When I clear the category search box
    Then the Parent category filter should not list the deleted category
