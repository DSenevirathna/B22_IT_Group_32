@sm @ui
Feature: Sales Management UI

  # the Admin API login is only used to prepare and remove the test data
  Background:
    Given I am logged in to the Admin API as admin
    And I am logged in to the Admin App as admin

  @SM-UI-04
  Scenario: Selling a plant shows a success message and the new sale
    Given a plant for sale with price "100.00" and stock 10
    When I sell 2 units of the plant for sale on the Sell Plant page
    Then I should see the text "Sale completed successfully"
    And the sales list should show the plant for sale with quantity "2", total price "200.00" and customer "Admin"

  @SM-UI-05
  Scenario: A plant must be selected
    Given a plant for sale with price "100.00" and stock 10
    When I sell 1 unit on the Sell Plant page without selecting a plant
    Then the sales page should show the error "Plant is required" below the "Plant" field
    And I should still be on the Sell Plant page

  @SM-UI-06
  Scenario: The quantity cannot exceed the available stock
    Given a plant for sale with price "50.00" and stock 3
    When I sell 4 units of the plant for sale on the Sell Plant page
    Then the sales page should show the error "Only 3 items available in stock" below the "Quantity" field
    And I should still be on the Sell Plant page
    And the remaining stock of the plant for sale should be 3

  @SM-UI-11
  Scenario: The sold-to date cannot be before the sold-from date
    Given a plant for sale with price "100.00" and stock 10
    And 1 unit of the plant for sale has already been sold
    When I filter the sales list of the plant for sale from "2026-11-25" to "2026-11-20"
    Then the sales page should show the error '"Sold to" must be on or after "Sold from"' below the "Sold to" field
    And the sales list should show the plant for sale with quantity "1", total price "100.00" and customer "Admin"

  @SM-UI-12
  Scenario: Deleting a sale after confirming the dialog
    Given a plant for sale with price "100.00" and stock 10
    And 2 units of the plant for sale have already been sold
    When I choose to delete the sale of the plant for sale in the sales list
    Then the delete sale dialog should ask 'Are you sure you want to delete the sale of 2 × "{plant}" to Admin? The quantity will be returned to stock.'
    When I confirm deleting the sale
    Then I should see the text "Sale deleted successfully"
    And the sales list of the plant for sale should show "No sales found"
    And the remaining stock of the plant for sale should be 10

  # BUG-SM-01: View users opens the Plants page
  @SM-UI-15 @known-bug
  Scenario: The View users link on the dashboard opens the Users page
    When I follow the View users link on the dashboard
    Then the dashboard link should open "/admin/users" with the heading "Users"
