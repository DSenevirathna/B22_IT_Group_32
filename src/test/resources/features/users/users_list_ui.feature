@um @ui
Feature: Admin Users page

  @UM-UI-01
  Scenario: The list shows clients, newest first, 10 per page
    Given one active and one inactive client exist
    And I am logged in to the Admin App as admin
    When I open the Users page
    Then the Users page should show the client list with its columns
    And the status badges should be green for Active and grey for Inactive

  @UM-UI-02
  Scenario Outline: Search by username or email ignores case
    Given I am logged in to the Admin App as admin
    And I open the Users page
    When I search users for "<text>"
    Then every row on the Users page should contain "<text>"
    Examples:
      | text    |
      | USER    |
      | EXAMPLE |

  @UM-UI-02
  Scenario Outline: A search with no match says so
    Given I am logged in to the Admin App as admin
    And I open the Users page
    When I search users for "<text>"
    Then the Users page should show "No users found"
    Examples:
      | text   |
      | zzzzzz |
      | %      |

  @UM-UI-03
  Scenario: The status filter narrows the list
    Given one active and one inactive client exist
    And I am logged in to the Admin App as admin
    And I open the Users page
    Then the status filter should be "All"
    And the Users page should show both statuses
    When I filter users by "Active"
    Then only "Active" users should be shown
    When I filter users by "Inactive"
    Then only "Inactive" users should be shown
    When I filter users by "All"
    Then the Users page should show both statuses

  @UM-UI-04
  Scenario: The list can be sorted
    Given I am logged in to the Admin App as admin
    When I open the Users page
    Then the users should be ordered by "Registered Date" "desc"
    And sorting by "Username" "asc" should work
    And sorting by "Username" "desc" should work
    And sorting by "Registered Date" "asc" should work
    And sorting by "Registered Date" "desc" should work

  @UM-UI-10
  Scenario: A guest is sent to the Admin login page
    When a guest opens the Users page
    Then the Admin login page should be shown without any user data
