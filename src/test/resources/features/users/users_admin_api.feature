@um @api
Feature: Admin user management API

  @UM-API-01
  Scenario: Admin lists users with default settings
    Given I am logged in to the Admin API as admin
    When the admin requests the user list with "" set to ""
    Then the response status should be 200
    And the default user list should hold up to 10 clients, newest first

  @UM-API-02
  Scenario Outline: Search finds users by username or email
    Given I am logged in to the Admin API as admin
    When the admin requests the user list with "search" set to "<text>"
    Then the response status should be 200
    And every listed user should contain "<text>" in the username or email
    Examples:
      | text    |
      | USER    |
      | EXAMPLE |

  @UM-API-02
  Scenario: Status filter shows inactive users only
    Given I am logged in to the Admin API as admin
    When the admin requests the user list with "status" set to "INACTIVE"
    Then the response status should be 200
    And every listed user should be inactive

  @UM-API-02
  Scenario: Users can be sorted by username
    Given I am logged in to the Admin API as admin
    When the admin requests the user list sorted by username ascending
    Then the response status should be 200
    And the usernames should be in A to Z order

  @UM-API-02
  Scenario: A page after the last one is empty
    Given I am logged in to the Admin API as admin
    When the admin requests the user list with "page" set to "9999"
    Then the response status should be 200
    And the user list should be empty

  @UM-API-03
  Scenario Outline: Invalid list parameters are rejected
    Given I am logged in to the Admin API as admin
    When the admin requests the user list with "<name>" set to "<value>"
    Then the response status should be 400
    And the user list error should start with "<message>"
    Examples:
      | name    | value | message                        |
      | page    | 0     | Page must be 1 or greater      |
      | size    | 101   | Size must be between 1 and 100 |
      | sortBy  | abc   | Invalid sortBy value. Allowed: |
      | sortDir | up    | Invalid sortDir value. Allowed: asc, desc |

  @UM-API-08
  Scenario Outline: A guest cannot use user management
    When a guest calls "<method>" on "<path>"
    Then the response status should be 401
    And the message should be "Authentication required"
    Examples:
      | method | path                              |
      | GET    | /api/admin/users                  |
      | PATCH  | /api/admin/users/99999/deactivate |
      | PATCH  | /api/admin/users/99999/activate   |

  @UM-API-08
  Scenario Outline: A client cannot use user management
    Given I am logged in to the Client API as user
    When the logged-in client calls "<method>" on "<path>"
    Then the response status should be 403
    And the message should be "You do not have permission to access this resource"
    Examples:
      | method | path                              |
      | GET    | /api/admin/users                  |
      | PATCH  | /api/admin/users/99999/deactivate |
      | PATCH  | /api/admin/users/99999/activate   |
@UM-API-07
  Scenario Outline: An unknown user id is not found
    Given I am logged in to the Admin API as admin
    When the logged-in client calls "PATCH" on "/api/admin/users/99999/<action>"
    Then the response status should be 404
    And the message should be "User not found"
    Examples:
      | action     |
      | deactivate |
      | activate   |