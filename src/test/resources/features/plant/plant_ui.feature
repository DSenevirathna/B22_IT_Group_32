@pm @ui
Feature: Plant Management UI

  Background:
    Given I am logged in to the Admin App as admin
    And a sub-category exists for the plant UI tests

  @PM-UI-01
  Scenario: Add a plant with valid data
    When I add a plant with a unique name, price "12.5" and quantity "10"
    Then I should see the text "Plant created successfully"
    And the plants list should show the new plant

  @PM-UI-03 @PM-UI-04 @PM-UI-06 @PM-UI-07
  Scenario Outline: Add plant validation messages
    When I add a plant named "<name>" with price "<price>" and quantity "<qty>"
    Then I should see the text "<message>"
    Examples:
      | name       | price    | qty | message                                        |
      | ab         | 12.5     | 10  | Plant name must be between 3 and 25 characters |
      | Price Test | 10000.01 | 10  | Price cannot exceed 10000.00                   |
      | Price Test |          | 10  | Price is required                              |
      | Qty Test   | 12.5     | -1  | Quantity cannot be negative                    |

  # BUG-PM-03: the page saves price 0, so this scenario is expected to FAIL
  @PM-UI-20 @known-bug
  Scenario: Price 0 is rejected
    When I add a plant named "Zero Price" with price "0" and quantity "10"
    Then I should see the text "Price must be greater than 0"

  @PM-UI-12
  Scenario: The Low badge is shown for quantity 4
    Given a plant with quantity "4" exists in the system
    Then the new plant should show the Low badge

  # BUG-PM-01: the page shows Low for quantity 5, so this scenario is expected to FAIL
  @PM-UI-12 @known-bug
  Scenario: The Low badge is not shown for quantity 5
    Given a plant with quantity "5" exists in the system
    Then the new plant should not show the Low badge

  @PM-UI-15
  Scenario: Search with no matching plant
    When I search the plants list for "zzzzzz"
    Then I should see the text "No plants found"