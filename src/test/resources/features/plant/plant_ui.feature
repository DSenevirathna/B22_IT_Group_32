@pm @ui
Feature: Plant Management UI

  Background:
    Given I am logged in to the Admin App as admin

  @pm-original @PM-UI-01
  Scenario: Add a plant with valid data
    When I add a plant with a unique name, price "12.5" and quantity "10"
    Then the plant creation confirmation should be shown
    And the plants list should show the new plant with its submitted details

  @pm-original
  Scenario Outline: Show a validation message for an invalid plant field
    When I add a plant named "<name>" with price "<price>" and quantity "<qty>"
    Then the plant form should show "<message>" for "<field>"
    @PM-UI-03
    Examples: Name below the minimum
      | name       | price    | qty | field      | message                                       |
      | ab         | 12.5     | 10  | Plant Name | Plant name must be between 3 and 25 characters |

    @PM-UI-06
    Examples: Price above the maximum
      | name       | price    | qty | field      | message                                       |
      | Price Test | 10000.01 | 10  | Price      | Price cannot exceed 10000.00                   |

    @PM-UI-04
    Examples: Price is missing
      | name       | price    | qty | field      | message                                       |
      | Price Test |          | 10  | Price      | Price is required                             |

    @PM-UI-07
    Examples: Negative quantity
      | name       | price    | qty | field      | message                                       |
      | Qty Test   | 12.5     | -1  | Quantity   | Quantity cannot be negative                   |

  # BUG-PM-03: the page saves price 0, so this scenario is expected to FAIL
  @PM-UI-20 @known-bug @BUG-PM-03
  Scenario: Price 0 is rejected
    When I add a plant named "Zero Price" with price "0" and quantity "10"
    Then the plant form should show "Price must be greater than 0" for "Price"

  @pm-original @PM-UI-12
  Scenario: The Low badge is shown for quantity 4
    Given a plant with quantity "4" exists in the system
    Then the new plant should show the Low badge

  # BUG-PM-01: the page shows Low for quantity 5, so this scenario is expected to FAIL
  @pm-original @PM-UI-12 @known-bug @BUG-PM-01
  Scenario: The Low badge is not shown for quantity 5
    Given a plant with quantity "5" exists in the system
    Then the new plant should not show the Low badge

  @pm-original @PM-UI-15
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

  @pm-added @pm-original @PM-UI-02
  Scenario: Reject a plant name made only of spaces
    When I add a plant named "   " with price "12.50" and quantity "10"
    Then the plant form should show "Plant name is required" for "Plant Name"
    And the invalid plant submission should not create a record
    And the invalid plant submission should not create a record

  @pm-added @pm-original @PM-UI-05
  Scenario: Edit quantity while keeping the plant's name
    Given an owned UI plant fixture exists
    When I edit the owned plant from the admin list
    And I save the edited plant with quantity "20"
    Then the updated quantity 20 should be listed under the original name

  @pm-added @pm-original @PM-UI-08
  Scenario: The add form offers subcategories grouped under their parent
    When I open the new plant form with a subcategory fixture available
    Then the category dropdown should group the subcategory under its nonselectable parent

  @pm-added @pm-original @PM-UI-09
  Scenario: Reject a duplicate name in a different case
    Given an owned UI plant fixture exists
    When I try to add the fixture name in a different case on the admin form
    Then the plant form should show "Plant name already exists" for "Plant Name"

  @pm-added @pm-original @PM-UI-10
  Scenario: Edit an existing plant's price
    Given an owned UI plant fixture exists
    When I edit the owned plant from the admin list
    Then the edit form should show the original price with two decimals
    When I save the edited plant with price "15.00"
    Then the edited price should be shown on the plant list

  @pm-added @pm-original @PM-UI-11
  Scenario: The edit page handles a numeric ID that does not exist
    Given an owned UI plant ID no longer exists
    When I open the edit page for the removed plant ID
    Then the edit page should report that the plant was not found

  @pm-added @pm-original @PM-UI-13
  Scenario: Delete a plant without sales after confirming
    Given an owned UI plant fixture exists
    When I open the delete confirmation for the owned plant
    Then the plant delete dialog should name the plant and offer Cancel and Delete
    When I choose "Delete" in the plant delete dialog
    Then the plant should be deleted and absent from the admin list

  @pm-added @pm-original @PM-UI-14
  Scenario: A plant with sales cannot be deleted from the admin list
    Given an owned UI plant fixture exists
    And the owned UI plant fixture has a recorded sale
    When I open the delete confirmation for the owned plant
    Then the plant delete dialog should name the plant and offer Cancel and Delete
    When I choose "Delete" in the plant delete dialog
    Then the app should refuse deletion because of sales and keep the plant

  @pm-added @pm-optional @PM-UI-24
  Scenario: The form accepts zero quantity and the list shows a Low badge
    When I submit a new plant form with a price of "12.50" and quantity "0"
    Then the created plant should have zero quantity and a Low badge

  @pm-added @pm-optional @PM-UI-33
  Scenario: Canceling a delete confirmation leaves the plant in the list
    Given an owned UI plant fixture exists
    When I open the delete confirmation for the owned plant
    And I choose "Cancel" in the plant delete dialog
    Then the owned plant should remain in the admin list
