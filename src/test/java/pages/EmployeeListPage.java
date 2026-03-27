package pages;

import base.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class EmployeeListPage {

    private final WebDriver driver = DriverFactory.getDriver();

    private final By employeeIdSearchInput = By.xpath(
            "(//label[contains(.,'Employee Id')]/ancestor::div[contains(@class,'oxd-input-group')]//input)[1]");
    private final By searchButton = By.xpath("//button[@type='submit' and normalize-space()='Search']");
    private final By tableRows = By.cssSelector(".oxd-table-body .oxd-table-card");
    private final By firstRowCell = By.cssSelector(".oxd-table-body .oxd-table-card .oxd-table-cell");
    private final By loader = By.cssSelector("div.oxd-form-loader");

    public void enterEmployeeIdForSearch(String employeeId) {
        WebElement input = new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(employeeIdSearchInput));
        input.clear();
        input.sendKeys(employeeId);
    }

    public void clickSearch() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(searchButton)).click();
        waitForResults();
    }

    public int getResultRowCount() {
        return driver.findElements(tableRows).size();
    }

    public boolean resultContainsFirstAndLastName(String firstName, String lastName) {
        String expectedFirst = firstName == null ? "" : firstName.toLowerCase();
        String expectedLast = lastName == null ? "" : lastName.toLowerCase();
        List<WebElement> rows = driver.findElements(tableRows);
        for (WebElement row : rows) {
            String rowText = row.getText().toLowerCase();
            if (rowText.contains(expectedFirst) && rowText.contains(expectedLast)) {
                return true;
            }
        }
        return false;
    }

    public void openFirstResultProfile() {
        waitForResults();
        List<WebElement> cells = driver.findElements(firstRowCell);
        if (!cells.isEmpty()) {
            cells.get(0).click();
        }
    }

    private void waitForResults() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(loader));
        } catch (Exception ignored) {
        }
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(tableRows));
    }
}
