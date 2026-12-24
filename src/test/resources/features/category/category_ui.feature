Feature: Category Management UI
  Admin App Category List page (/admin/categories) and Add / Edit Category page.
  Expected behaviour and messages follow SRS v2.2 sections 2.4 and 6.3.
  Test data is created through the API with unique names and deleted after each scenario.

  Background:
    Given I am logged in to the Admin App as admin

  # Task 1 needs an empty database; on a shared database the same message is
  # checked with a search that matches no category.
  @cm @ui @CM-UI-01
  Scenario: The category list shows "No category found" when no category matches
    When I open the category list page
    And I search the category list page for "zzzzzz"
    Then I should see the text "No category found"
    And the category list page should have no rows

  @cm @ui @CM-UI-02
  Scenario: Search finds categories by part of the name, ignoring case
    Given a main category with a unique name exists
    When I open the category list page
    And I search the category list page for part of that name in lower case
    Then the category list page should show only names containing the search text
    And the category list page should include the created category

  @cm @ui @CM-UI-03
  Scenario: The parent filter shows only the sub-categories of the chosen parent
    Given a main category with 2 sub-categories exists
    When I open the category list page
    And I choose that main category in the parent filter
    Then the category list page should show only the sub-categories of that main category

  @cm @ui @CM-UI-04
  Scenario: Categories are sorted by ID ascending by default and can be sorted descending
    Given 3 main categories sharing a unique search token exist, created out of name order
    When I open the category list page
    And I search the category list page for that token
    Then the category list page rows should be in the order "Cq, Aq, Bq"
    When I click the "Name" column header
    And I click the "ID" column header
    Then the category list page rows should be in the order "Cq, Aq, Bq"
    When I click the "ID" column header
    Then the category list page rows should be in the order "Bq, Aq, Cq"

  @cm @ui @CM-UI-05
  Scenario: Categories can be sorted by name in ascending and descending order
    Given 3 main categories sharing a unique search token exist, created out of name order
    When I open the category list page
    And I search the category list page for that token
    And I click the "Name" column header
    Then the category list page rows should be in the order "Aq, Bq, Cq"
    When I click the "Name" column header
    Then the category list page rows should be in the order "Cq, Bq, Aq"

  # Main categories (no parent) come first ascending and last descending;
  # equal sort values are ordered by ID (SRS 4.8, 6.3.1).
  @cm @ui @CM-UI-06
  Scenario: Categories can be sorted by parent category
    Given 2 main categories with 1 sub-category each, sharing a unique search token, exist
    When I open the category list page
    And I search the category list page for that token
    And I click the "Parent" column header
    Then the category list page rows should be in the order "Ap, Bp, Sa, Sb"
    When I click the "Parent" column header
    Then the category list page rows should be in the order "Sb, Sa, Ap, Bp"

  @cm @ui @CM-UI-07
  Scenario: The Add Category button opens the Add Category page
    When I open the category list page
    And I click the Add Category button
    Then the browser should show the "/admin/categories/add" page
    And I should see the text "Add Category"

  @cm @ui @CM-UI-08
  Scenario: Saving the form with an empty name shows the required message
    When I open the Add Category page
    And I save the category form with the name ""
    Then I should see the text "Category name is required"
    And the browser should show the "/admin/categories/add" page

  @cm @ui @CM-UI-09
  Scenario: Saving the form with a 2-character name shows the length message
    When I open the Add Category page
    And I save the category form with the name "ab"
    Then I should see the text "Category name must be between 3 and 10 characters"
    And the browser should show the "/admin/categories/add" page

  @cm @ui @CM-UI-10
  Scenario: Saving a duplicate name under the same parent in different case is rejected
    Given a main category with a unique name exists
    When I open the Add Category page
    And I save the category form with the existing name in different case
    Then I should see the text "Category name already exists"
    And the browser should show the "/admin/categories/add" page

  @cm @ui @CM-UI-11
  Scenario: The Parent Category dropdown lists main categories only
    Given a sub-category exists
    When I open the Add Category page
    Then the parent dropdown should list that main category but not its sub-category

  @cm @ui @CM-UI-12
  Scenario: A main category is created with leading and trailing spaces removed
    When I open the Add Category page
    And I save the category form with a unique name surrounded by spaces
    Then the browser should show the "/admin/categories" page
    And I should see the text "Category created successfully"
    And the new category should be saved as a main category without the spaces

  @cm @ui @CM-UI-13
  Scenario: An existing sub-category can be renamed
    Given a sub-category exists
    When I open the category list page
    And I edit that sub-category in the list and give it a new unique name
    Then the browser should show the "/admin/categories" page
    And I should see the text "Category updated successfully"
    And that sub-category should now have the new name

  @cm @ui @CM-UI-14
  Scenario: The edit page for a category that does not exist shows "Category not found"
    When I open the edit page for category ID 999999
    Then I should see the text "Category not found"
    And I should see the text "Back to Categories"

  @cm @ui @CM-UI-15
  Scenario: A category without sub-categories or plants can be deleted
    Given a main category with a unique name exists
    When I open the category list page
    And I delete that main category in the list and confirm
    Then I should see the text "Category deleted successfully"
    And that main category should no longer exist
