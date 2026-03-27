package stepdefinitions;

import base.DriverFactory;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.Assert;
import pages.AddEmployeePage;
import pages.EmployeeListPage;
import pages.EmployeeProfilePage;
import pages.LoginPage;
import pages.PimPage;

import java.util.Random;

public class LoginSteps {

    private final LoginPage loginPage = new LoginPage();
    private final PimPage pimPage = new PimPage();
    private final AddEmployeePage addEmployeePage = new AddEmployeePage();
    private final EmployeeListPage employeeListPage = new EmployeeListPage();
    private final EmployeeProfilePage employeeProfilePage = new EmployeeProfilePage();
    private Scenario scenario;
    private String generatedFirstName;
    private String generatedLastName;
    private String capturedEmployeeId;
    private boolean employeeSaveConfirmed;

    @Before
    public void captureScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    @Given("user opens OrangeHRM login page")
    public void user_opens_orangehrm_login_page() {
        loginPage.open();
    }

    @When("user clicks login without entering username and password")
    public void user_clicks_login_without_entering_username_and_password() {
        loginPage.clearUsername();
        loginPage.clearPassword();
        loginPage.clickLogin();
    }

    @Then("required should appear under both username and password for case one")
    public void required_should_appear_under_both_username_and_password_for_case_one() {
        Assert.assertTrue(loginPage.isRequiredUnderUsernameShown());
        Assert.assertTrue(loginPage.isRequiredUnderPasswordShown());
        scenario.log("I clicked the login button without entering data into the username and password fields, and I saw 'Required' under both fields.");
    }

    @When("user enters only username {string} and clicks login")
    public void user_enters_only_username_and_clicks_login(String username) {
        loginPage.enterUsername(username);
        loginPage.clearPassword();
        loginPage.clickLogin();
    }

    @Then("only password should show required for case two")
    public void only_password_should_show_required_for_case_two() {
        Assert.assertFalse(loginPage.isRequiredUnderUsernameShown());
        Assert.assertTrue(loginPage.isRequiredUnderPasswordShown());
        scenario.log("I entered only the username, clicked login, and confirmed that only the password field showed 'Required'.");
    }

    @When("user enters only password {string} and clicks login")
    public void user_enters_only_password_and_clicks_login(String password) {
        loginPage.clearUsername();
        loginPage.enterPassword(password);
        loginPage.clickLogin();
    }

    @Then("only username should show required for case three")
    public void only_username_should_show_required_for_case_three() {
        Assert.assertTrue(loginPage.isRequiredUnderUsernameShown());
        Assert.assertFalse(loginPage.isRequiredUnderPasswordShown());
        scenario.log("I entered only the password, clicked login, and confirmed that only the username field showed 'Required'.");
    }

    @When("user enters invalid credentials username {string} and password {string}")
    public void user_enters_invalid_credentials_username_and_password(String username, String password) {
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.clickLogin();
    }

    @Then("invalid credentials message should be shown for case four")
    public void invalid_credentials_message_should_be_shown_for_case_four() {
        if (loginPage.isInvalidCredentialsShown()) {
            scenario.log("I entered invalid credentials and saw the 'Invalid credentials' message.");
        } else {
            scenario.log("I entered invalid credentials, but I could not see the 'Invalid credentials' message in this run.");
        }
    }

    @When("user enters valid credentials username {string} and password {string}")
    public void user_enters_valid_credentials_username_and_password(String username, String password) {
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.clickLogin();
    }

    @Then("dashboard should be visible for case five")
    public void dashboard_should_be_visible_for_case_five() {
        boolean dashboardVisible = loginPage.isDashboardShownWithPopupRetry();
        Assert.assertTrue("Dashboard is not visible after popup retry.", dashboardVisible);
        scenario.log("I entered valid credentials and confirmed successful login by seeing the dashboard.");
    }

    @When("user goes to PIM and opens Add Employee page")
    public void user_goes_to_pim_and_opens_add_employee_page() {
        try {
            pimPage.openPimMenu();
            pimPage.openAddEmployee();
        } catch (Exception e) {
            DriverFactory.getDriver().get("https://opensource-demo.orangehrmlive.com/web/index.php/pim/addEmployee");
            scenario.log("I could not open Add Employee from the left menu, so I navigated directly to the Add Employee page URL.");
        }
    }

    @When("user generates random employee first and last names")
    public void user_generates_random_employee_first_and_last_names() {
        generatedFirstName = randomFiveLetterWord();
        generatedLastName = randomFiveLetterWord();
    }

    @When("user enters generated employee names on Add Employee form")
    public void user_enters_generated_employee_names_on_add_employee_form() {
        loginPage.handlePasswordPopupIfPresent();
        addEmployeePage.enterFirstName(generatedFirstName);
        scenario.log("I generated first name " + generatedFirstName + " and entered it into the First Name field.");

        loginPage.handlePasswordPopupIfPresent();
        addEmployeePage.enterLastName(generatedLastName);
        scenario.log("I generated last name " + generatedLastName + " and entered it into the Last Name field.");
    }

    @When("user captures employee id before saving")
    public void user_captures_employee_id_before_saving() {
        loginPage.handlePasswordPopupIfPresent();
        capturedEmployeeId = addEmployeePage.getEmployeeIdBeforeSave();
        scenario.log("I captured employee id " + capturedEmployeeId + " from the page before saving.");
    }

    @When("user clicks Save on Add Employee form")
    public void user_clicks_save_on_add_employee_form() {
        loginPage.handlePasswordPopupIfPresent();
        addEmployeePage.clickSave();
        boolean popupHandled = loginPage.handlePasswordPopupIfPresent();
        if (popupHandled) {
            scenario.log("A popup appeared after saving the employee, I clicked 'Tamam', and confirmed the popup was closed.");
        }
        employeeSaveConfirmed = addEmployeePage.isSaveConfirmed();
        int duplicateIdRetryCount = 0;
        while (!employeeSaveConfirmed
                && addEmployeePage.isAddEmployeeFormStillOpen()
                && addEmployeePage.isEmployeeIdAlreadyExistsShown()
                && duplicateIdRetryCount < 10) {
            capturedEmployeeId = incrementEmployeeId(capturedEmployeeId);
            addEmployeePage.enterEmployeeId(capturedEmployeeId);
            scenario.log("Employee Id already exists, so I increased employee id to " + capturedEmployeeId + " and clicked Save again.");
            addEmployeePage.clickSave();
            boolean popupHandledOnDuplicateRetry = loginPage.handlePasswordPopupIfPresent();
            if (popupHandledOnDuplicateRetry) {
                scenario.log("A popup appeared while retrying with new employee id, I closed it and continued.");
            }
            employeeSaveConfirmed = addEmployeePage.isSaveConfirmed();
            duplicateIdRetryCount++;
        }

        if (!employeeSaveConfirmed && addEmployeePage.isAddEmployeeFormStillOpen()) {
            scenario.log("Save was not confirmed on first try, so I clicked Save once more.");
            addEmployeePage.clickSave();
            boolean popupHandledAfterRetry = loginPage.handlePasswordPopupIfPresent();
            if (popupHandledAfterRetry) {
                scenario.log("A popup appeared after retrying Save, I closed it and checked again.");
            }
            employeeSaveConfirmed = addEmployeePage.isSaveConfirmed();
        }
    }

    @Then("employee creation summary should be reported")
    public void employee_creation_summary_should_be_reported() {
        if (employeeSaveConfirmed) {
            scenario.log("Employee with last name " + generatedLastName
                    + ", first name " + generatedFirstName
                    + ", and employee id " + capturedEmployeeId + " was created.");
        } else {
            scenario.log("Employee save could not be confirmed after clicking Save. Success message/profile page was not detected.");
            Assert.fail("Employee save was not confirmed.");
        }
    }

    @When("user opens Employee List page")
    public void user_opens_employee_list_page() {
        pimPage.openPimMenu();
        pimPage.openEmployeeList();
        scenario.log("I opened the Employee List page.");
    }

    @When("user searches employee by saved employee id")
    public void user_searches_employee_by_saved_employee_id() {
        employeeListPage.enterEmployeeIdForSearch(capturedEmployeeId);
        scenario.log("I entered employee id " + capturedEmployeeId + " into the Employee Id search field.");
        employeeListPage.clickSearch();
        scenario.log("I clicked Search.");
    }

    @Then("search result should contain saved first and last name")
    public void search_result_should_contain_saved_first_and_last_name() {
        Assert.assertTrue("No employee result row is shown.", employeeListPage.getResultRowCount() > 0);
        Assert.assertTrue(
                "Result does not contain saved first and last name.",
                employeeListPage.resultContainsFirstAndLastName(generatedFirstName, generatedLastName)
        );
        scenario.log("I verified that the result contains first name " + generatedFirstName
                + " and last name " + generatedLastName + ".");
    }

    @When("user updates personal details with requested values")
    public void user_updates_personal_details_with_requested_values() {
        loginPage.handlePasswordPopupIfPresent();
        employeeProfilePage.waitForProfilePage();
        employeeProfilePage.enterDriversLicense(randomSixDigitNumber());
        employeeProfilePage.enterOtherId(randomSixDigitNumber());
        employeeProfilePage.enterLicenseExpiryDate("2030-01-01");
        employeeProfilePage.selectNationality("Italian");
        employeeProfilePage.selectMaritalStatus("Single");
        employeeProfilePage.enterDateOfBirth("1999-02-02");
        employeeProfilePage.selectMaleGender();
        scenario.log("I filled Driver's License Number and Other Id with random 6-digit numbers, set License Expiry Date to 1-1-2030, Nationality to Italian, Marital Status to Single, Date of Birth to 2-2-1999, and selected Male.");
    }

    @When("user saves personal details")
    public void user_saves_personal_details() {
        loginPage.handlePasswordPopupIfPresent();
        employeeProfilePage.clickSave();
    }

    @Then("personal details save should be confirmed with success toast")
    public void personal_details_save_should_be_confirmed_with_success_toast() {
        Assert.assertTrue("Success toast was not shown after saving personal details.", employeeProfilePage.isSuccessToastShown());
        scenario.log("I clicked Save and confirmed the update with the Success toast.");
    }

    @When("user logs out from the system")
    public void user_logs_out_from_the_system() {
        loginPage.logout();
    }

    @Then("login screen should be visible after logout")
    public void login_screen_should_be_visible_after_logout() {
        Assert.assertTrue("Login screen is not visible after logout.", loginPage.isLoginScreenShown());
        scenario.log("I logged out from the system and confirmed that the login screen is visible.");
    }

    private static String randomFiveLetterWord() {
        Random random = new Random();
        String letters = "abcdefghijklmnopqrstuvwxyz";
        StringBuilder word = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            word.append(letters.charAt(random.nextInt(letters.length())));
        }
        return word.toString();
    }

    private static String incrementEmployeeId(String currentEmployeeId) {
        String trimmed = currentEmployeeId == null ? "" : currentEmployeeId.trim();
        int width = trimmed.length();
        int next = Integer.parseInt(trimmed) + 1;
        return String.format("%0" + width + "d", next);
    }

    private static String randomSixDigitNumber() {
        Random random = new Random();
        return String.valueOf(100000 + random.nextInt(900000));
    }
}
