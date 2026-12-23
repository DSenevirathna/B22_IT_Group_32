Feature: Smoke test (setup check)

  @smoke @api
  Scenario: The application and the database are running
    When I call the health endpoint
    Then the response status should be 200
    And the database status should be "UP"

  @smoke @ui
  Scenario: The Admin App login works
    Given I am logged in to the Admin App as admin
    Then I should see the text "Dashboard"