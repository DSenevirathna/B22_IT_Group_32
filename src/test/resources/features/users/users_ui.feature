@um @ui
Feature: User Management and My Purchases UI

  # BUG-UM-02: Cancel still deactivates the user
  @UM-UI-06 @known-bug
  Scenario: Cancelling the deactivate dialog changes nothing
    Given I am logged in to the Admin App as admin
    And a new active client exists for the user UI tests
    When I click Deactivate for that client and then Cancel
    Then that client should still be Active

  # BUG-UM-03: the date is shown in UTC
  @UM-UI-16 @known-bug
  Scenario: Purchase date is shown in Sri Lanka time
    Given a new client has bought a plant
    When that client opens My Purchases
    Then the purchase date should be shown in Sri Lanka time