@um @ui
Feature: My Purchases screen

  # BUG-UM-01: other clients' purchases are shown, so this is expected to FAIL
  @UM-UI-11 @known-bug
  Scenario: A client sees only their own purchases on screen
    Given buyer03 has two purchases and user has one
    When buyer03 logs in and opens My Purchases
    Then the other client's purchase should not be listed
    And each row should have total equal to unit price times quantity
    And My Purchases should be newest first
    And no edit or cancel action should be offered

  @UM-UI-12
  Scenario: My Purchases can be sorted
    Given I am logged in to the Client API as user
    And the client has three different purchases
    When user logs in and opens My Purchases
    Then My Purchases should be newest first
    And the My Purchases heading "Plant" should sort "asc" and "desc"
    And the My Purchases heading "Quantity" should sort "asc" and "desc"
    And the My Purchases heading "Total Price" should sort "asc" and "desc"
    And the My Purchases heading "Purchase Date" should sort "asc" and "desc"

  @UM-UI-13
  Scenario: The unit price stays as it was at purchase time
    Given user has bought 2 of a new plant priced 10
    And the price of that new plant is changed to 15
    When user logs in and opens My Purchases
    Then the screen should list that plant with quantity 2, unit price 10 and total 20
    When user buys 1 more of that new plant
    Then the screen should list that plant with quantity 1, unit price 15 and total 15

  # Fails at login while newly registered clients cannot log in
  @UM-UI-14 @known-bug
  Scenario: A new client sees the empty purchases message
    When a newly registered client logs in and opens My Purchases
    Then the screen should say "You have not made any purchases yet."

  @UM-UI-15
  Scenario: A guest is sent to login and then back to My Purchases
    When a guest opens My Purchases directly
    Then the Client login page should be shown
    When the guest signs in as user on that page
    Then the client should be returned to My Purchases
