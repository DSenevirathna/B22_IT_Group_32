@sm @ui
Feature: Sales Management and Dashboard UI

  # the Admin API login is only used to prepare and remove the test data
  Background:
    Given I am logged in to the Admin API as admin
    And I am logged in to the Admin App as admin

  @SM-UI-01
  Scenario: The Sell Plant page opens with an empty form
    Given a plant for sale with price "100.00" and stock 10
    When I open the Sell Plant page from the sales list
    Then I should be on the Sell Plant page
    And the sale form should be empty, with "Select a plant" in the Plant dropdown
    And the Sell Plant page should have a breadcrumb link "Sales" to "/admin/sales"

  @SM-UI-02
  Scenario: The Plant dropdown lists only plants in stock, sorted by name
    Given these plants are for sale:
      | plant           | price | stock |
      | Pothos          | 20.00 | 1500  |
      | Zebra Haworthia | 30.00 | 0     |
    When I open the Sell Plant page
    Then the Plant dropdown should offer "Pothos" but not "Zebra Haworthia"
    And the Plant dropdown should list only plants in stock, sorted by name

  # Bug ID to be confirmed: the dropdown shows "Stock: 1500" without a thousands separator (SRS 2.5)
  @SM-UI-02 @known-bug
  Scenario: The Plant dropdown shows the stock with a thousands separator
    Given these plants are for sale:
      | plant  | price | stock |
      | Pothos | 20.00 | 1500  |
    When I open the Sell Plant page
    Then the Plant dropdown should show the stock of "Pothos" as "(Stock: 1,500)"

  @SM-UI-03
  Scenario: The summary line shows unit price, quantity and total
    Given a plant for sale with price "100.00" and stock 10
    When I enter a sale of 2 units of the plant for sale on the Sell Plant page
    Then the sale summary should read "Unit price 100.00 × 2 = Total 200.00"

  @SM-UI-04
  Scenario: Selling a plant shows a success message and the new sale
    Given a plant for sale with price "100.00" and stock 10
    When I sell 2 units of the plant for sale on the Sell Plant page
    Then I should see the text "Sale completed successfully"
    And I should be on the Sales list page
    And the sales list should show the plant for sale with quantity "2", total price "200.00" and customer "Admin"

  @SM-UI-05
  Scenario: A plant must be selected
    Given a plant for sale with price "100.00" and stock 10
    When I sell 1 unit on the Sell Plant page without selecting a plant
    Then the sales page should show the error "Plant is required" below the "Plant" field
    And I should be on the Sell Plant page

  @SM-UI-06
  Scenario: The quantity cannot exceed the available stock
    Given a plant for sale with price "50.00" and stock 3
    When I sell 4 units of the plant for sale on the Sell Plant page
    Then the sales page should show the error "Only 3 items available in stock" below the "Quantity" field
    And I should be on the Sell Plant page
    And the remaining stock of the plant for sale should be 3

 
  @SM-UI-07
  Scenario: The Sell Plant page tells when no plant is in stock
    Given these plants are for sale:
      | plant    | price | stock |
      | Calathea | 75.00 | 0     |
    And "Calathea" is the only plant the Sell Plant page receives
    When I open the Sell Plant page
    Then I should see the text "No plants in stock. Go to Plants to add stock."
    And the Plant dropdown should offer no plant

  @SM-UI-08
  Scenario: Searching the sales by part of a plant name ignores letter case
    Given these plants are for sale:
      | plant       | price  | stock |
      | Peace Lily  | 100.00 | 10    |
      | Snake Plant | 50.00  | 10    |
    And the Admin has sold 1 unit of "Snake Plant"
    And the Admin has sold 1 unit of "Peace Lily"
    When I search the sales list for the first word of "Snake Plant" in upper case
    Then the sales list should show only "Snake Plant", not "Peace Lily", with quantity "1" and customer "Admin"

  # Bug ID to be confirmed: the page shows "Showing 1 of 1 sale" instead of "sales" (SRS 2.4)
  @SM-UI-08 @known-bug
  Scenario: The summary line of a single sale
    Given a plant for sale with price "50.00" and stock 10
    And 1 unit of the plant for sale has already been sold
    When I open the sales list of the plant for sale
    Then the sales list summary should read "Showing 1 of 1 sales"

  @SM-UI-09
  Scenario: The customer type Client shows only Client purchases
    Given these plants are for sale:
      | plant       | price  | stock |
      | Peace Lily  | 100.00 | 10    |
      | Snake Plant | 50.00  | 10    |
    And the Admin has sold 1 unit of "Peace Lily"
    And the Client has bought 1 unit of "Snake Plant"
    When I choose the customer type "Client" in the sales list of these plants
    Then the sales list should show only "Snake Plant", not "Peace Lily", with quantity "1" and customer "user"

  @SM-UI-10
  Scenario: The sold date filter uses the Sri Lanka calendar day
    Given a plant for sale with price "100.00" and stock 10
    And 1 unit of the plant for sale has already been sold
    When I filter the sales list of the plant for sale by the day before that sale
    Then the sales list should be empty with the message "No sales found"
    When I filter the sales list by the Sri Lanka date of that sale
    Then the sales list should show that sale with its sold date in Sri Lanka time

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
    And the delete sale dialog should have the buttons "Cancel" and "Delete"
    When I confirm deleting the sale
    Then I should see the text "Sale deleted successfully"
    And the sales list should be empty with the message "No sales found"
    And the remaining stock of the plant for sale should be 10

  @SM-UI-13
  Scenario: The sales list shows 10 sales per page
    Given a plant for sale with price "100.00" and stock 20
    And 11 sales of 1 unit of the plant for sale have already been made
    When I open the sales list of the plant for sale
    Then the sales list should show 10 sales
    And the sales list summary should read "Showing 1–10 of 11 sales"

  # Bug ID to be confirmed: the page shows an error instead of using the default page size (SRS 2.4)
  @SM-UI-13 @known-bug
  Scenario: An invalid page size in the address falls back to 10
    Given a plant for sale with price "100.00" and stock 20
    And 11 sales of 1 unit of the plant for sale have already been made
    When I open the sales list of the plant for sale with the page size "500" in the address
    Then the sales list should show no error
    And the sales list should show 10 sales
    And the sales list summary should read "Showing 1–10 of 11 sales"

  @SM-UI-14
  Scenario: The Sales card shows the number of sales and the total revenue
    Given the current dashboard summary is known
    And these plants are for sale:
      | plant       | price  | stock |
      | Peace Lily  | 100.00 | 20    |
      | Snake Plant | 50.00  | 10    |
    And the Admin has sold 12 units of "Peace Lily"
    And the Client has bought 1 unit of "Snake Plant"
    When I open the dashboard
    Then the Sales card should show 2 more sales and "1,250.00" more revenue
    When I follow the View sales link on the dashboard
    Then the dashboard link should open "/admin/sales" with the heading "Sales"

  # Bug ID to be confirmed: the top bar shows "QA Traning App · Admin" (SRS 2.1)
  @SM-UI-14 @known-bug
  Scenario: The top bar shows the application name
    When I open the dashboard
    Then the top bar should show the name "QA Training App · Admin"

  @SM-UI-15
  Scenario: The Client Users card counts only client accounts
    When I open the dashboard
    Then the Client Users card should count the accounts of the users list, without the Admin

  # BUG-SM-01: View users opens the Plants page
  @SM-UI-15 @known-bug
  Scenario: The View users link on the dashboard opens the Users page
    When I follow the View users link on the dashboard
    Then the dashboard link should open "/admin/users" with the heading "Users"
