@cm @ui
Feature: Category Management UI

  Background:
    Given I am logged in to the Admin App as admin

  # BUG-CM-01: Reset leaves the old text in the search box, so this scenario is expected to FAIL
  @CM-UI-02 @known-bug @BUG-CM-01
  Scenario: Reset clears the search box, the filter and the sort
    Given two categories exist for the category UI tests
    And the category list is sorted by name and searched for the new category
    When I reset the category list
    Then all categories should be listed from page 1 in ID order
    And the category search should be empty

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
  @CM-UI-14 @known-bug @BUG-CM-02
  Scenario: A very large ID in the Edit URL shows Category not found
    When I open the Edit Category page for the ID "99999999999999999999"
    Then Category not found should be shown with a Back to Categories button instead of the form

  # BUG-CM-03: the deleted category stays in the filter until a refresh, so this scenario is expected to FAIL
  @CM-UI-15 @known-bug @BUG-CM-03
  Scenario: A deleted main category is removed from the Parent category filter
    Given a main category exists for the category UI tests
    And the new category is listed in the Parent category filter
    When I delete the new category from the list
    Then I should see the text "Category deleted successfully"
    And the Parent category filter should not list the deleted category

  # ---- Task 1 test cases ----
  # A letter such as A stands for a category whose unique name ends with that letter.
  # CM-UI-14 (Edit page with the ID 999999) is already the first example of the CM-UI-14 outline above.

  @CM-UI-01
  Scenario: The category list shows 10 categories per page
    Given at least 11 categories exist
    When I open the category list
    Then all categories should be listed from page 1 in ID order
    And the page should show 10 categories

  # The shared database is never empty, so the empty list is reached with a search that has no match
  @CM-UI-01
  Scenario: An empty category list shows a message
    When I open the category list
    And I search the category list for "zzzzzz"
    Then I should see the text "No category found"
    And the page should show 0 categories

  @CM-UI-02
  Scenario: Search the list by part of the name, ignoring case
    Given these categories exist:
      | name | parent |
      | C    |        |
      | A    |        |
      | D    | C      |
      | B    | A      |
    When I open the category list
    And I search the category list for part of the names in lower case
    Then the category list should show "C, A, D, B" in this order

  @CM-UI-03
  Scenario: Filter the list by parent category
    Given these categories exist:
      | name | parent |
      | C    |        |
      | A    |        |
      | D    | C      |
      | B    | A      |
    When I open the category list
    And I filter the category list by the parent A
    Then the category list should show "B" in this order

  @CM-UI-04
  Scenario Outline: Sort the list by ID
    Given these categories exist:
      | name | parent |
      | C    |        |
      | A    |        |
      | D    | C      |
      | B    | A      |
    When I view these categories sorted by id in <direction> order
    Then the category list should show "<order>" in this order
    Examples:
      | direction  | order      |
      | ascending  | C, A, D, B |
      | descending | B, D, A, C |

  @CM-UI-05
  Scenario Outline: Sort the list by name
    Given these categories exist:
      | name | parent |
      | C    |        |
      | A    |        |
      | D    | C      |
      | B    | A      |
    When I view these categories sorted by name in <direction> order
    Then the category list should show "<order>" in this order
    Examples:
      | direction  | order      |
      | ascending  | A, B, C, D |
      | descending | D, C, B, A |

  # main categories have no parent, shown as "—"; they come first ascending and last descending
  @CM-UI-06
  Scenario Outline: Sort the list by parent
    Given these categories exist:
      | name | parent |
      | C    |        |
      | A    |        |
      | D    | C      |
      | B    | A      |
    When I view these categories sorted by parent in <direction> order
    Then the Parent column should show "<order>" in this order
    Examples:
      | direction  | order      |
      | ascending  | —, —, A, C |
      | descending | C, A, —, — |

  @CM-UI-07
  Scenario: Open the Add Category page from the list
    When I choose to add a category from the category list
    Then the Add Category page should open with an empty form

  @CM-UI-08
  Scenario: An empty category name shows an error
    When I open the Add Category page
    And I save a main category named ""
    Then the error "Category name is required" should be shown below the category name

  @CM-UI-09
  Scenario: A category name shorter than 3 characters shows an error
    When I open the Add Category page
    And I save a main category named "ab"
    Then the error "Category name must be between 3 and 10 characters" should be shown below the category name

  @CM-UI-10
  Scenario Outline: A duplicate name under the same parent shows an error
    Given these categories exist:
      | name | parent |
      | A    |        |
      | B    | A      |
    When I open the Add Category page
    And I save a category with the name of B in <case> case under the parent A
    Then the error "Category name already exists" should be shown below the category name
    Examples:
      | case  |
      | same  |
      | lower |

  @CM-UI-11
  Scenario: The Parent Category dropdown lists only main categories
    Given these categories exist:
      | name | parent |
      | C    |        |
      | A    |        |
      | D    | C      |
      | B    | A      |
    When I open the Add Category page
    Then the Parent Category dropdown should list A and C but no sub-category

  @CM-UI-12
  Scenario: Add a main category whose name has spaces around it
    When I open the Add Category page
    And I save a main category with a space before and after its name
    Then I should see the text "Category created successfully"
    And I should be back on the category list
    And the category should be saved as a main category without the spaces

  @CM-UI-13
  Scenario: Edit the name and the parent of a sub-category
    Given these categories exist:
      | name | parent |
      | C    |        |
      | A    |        |
      | D    | C      |
    When I rename the category D to E and move it to the parent A
    Then I should see the text "Category updated successfully"
    And the category list should show E under the parent A

  @CM-UI-15
  Scenario: Delete an unused category after confirming
    Given a main category exists for the category UI tests
    When I open the category list
    And I delete the new category from the list
    Then I should see the text "Category deleted successfully"
    And the deleted category should not be in the list
