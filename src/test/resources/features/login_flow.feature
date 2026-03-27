Feature: Login Flow Cases

  Scenario: Run all login cases in one browser session
    Given user opens OrangeHRM login page

    When user clicks login without entering username and password
    Then required should appear under both username and password for case one

    When user enters only username "admin123" and clicks login
    Then only password should show required for case two

    When user enters only password "admin" and clicks login
    Then only username should show required for case three

    When user enters invalid credentials username "admin123" and password "admin"
    Then invalid credentials message should be shown for case four

    When user enters valid credentials username "Admin" and password "admin123"
    Then dashboard should be visible for case five

    When user goes to PIM and opens Add Employee page
    And user generates random employee first and last names
    And user enters generated employee names on Add Employee form
    And user captures employee id before saving
    And user clicks Save on Add Employee form
    Then employee creation summary should be reported

    When user updates personal details with requested values
    And user saves personal details
    Then personal details save should be confirmed with success toast

    When user opens Employee List page
    And user searches employee by saved employee id
    Then search result should contain saved first and last name

    When user logs out from the system
    Then login screen should be visible after logout
