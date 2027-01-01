@pm @ui
Feature: Plant Management UI

  Background:
    Given I am logged in to the Admin App as admin

  @PM-UI-01
  Scenario: Add a plant with valid data
    When I add a plant with a unique name, price "12.5" and quantity "10"
    Then the plant creation confirmation should be shown
    And the plants list should show the new plant with its submitted details

  @PM-UI-03 @PM-UI-04 @PM-UI-06 @PM-UI-07
  Scenario Outline: Show a validation message for an invalid plant field
    When I add a plant named "<name>" with price "<price>" and quantity "<qty>"
    Then the plant form should show "<message>" for "<field>"
    Examples:
      | name       | price    | qty | field      | message                                       |
      | ab         | 12.5     | 10  | Plant Name | Plant name must be between 3 and 25 characters |
      | Price Test | 10000.01 | 10  | Price      | Price cannot exceed 10000.00                   |
      | Price Test |          | 10  | Price      | Price is required                             |
      | Qty Test   | 12.5     | -1  | Quantity   | Quantity cannot be negative                   |

  # BUG-PM-03: the page saves price 0, so this scenario is expected to FAIL
  @PM-UI-20 @known-bug @BUG-PM-03
  Scenario: Price 0 is rejected
    When I add a plant named "Zero Price" with price "0" and quantity "10"
    Then the plant form should show "Price must be greater than 0" for "Price"

  @PM-UI-12
  Scenario: The Low badge is shown for quantity 4
    Given a plant with quantity "4" exists in the system
    Then the new plant should show the Low badge

  # BUG-PM-01: the page shows Low for quantity 5, so this scenario is expected to FAIL
  @PM-UI-12 @known-bug @BUG-PM-01
  Scenario: The Low badge is not shown for quantity 5
    Given a plant with quantity "5" exists in the system
    Then the new plant should not show the Low badge

  @PM-UI-15
  Scenario: Search with no matching plant
    When I search the plants list for an unused plant name
    Then the plants list should show no matching results

  @PM-UI-31 @known-bug @BUG-PM-04
  Scenario: The second page shows the last of eleven matching plants
    Given eleven plants share a unique name prefix
    When I search the plant list for those eleven plants
    Then the first page should show ten matching plants out of eleven
    When I open the second page of the plant search results
    Then the second page should show the remaining plant and its correct summary