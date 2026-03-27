package pages;

import base.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AddEmployeePage {

    private final WebDriver driver = DriverFactory.getDriver();

    private final By firstNameInput = By.cssSelector("input[name='firstName']");
    private final By lastNameInput = By.cssSelector("input[name='lastName']");
    private final By employeeIdInput =
            By.xpath("(//label[contains(.,'Employee Id')]/following::input[contains(@class,'oxd-input')])[1]");
    private final By employeeIdAlreadyExistsMessage = By.xpath(
            "//label[contains(.,'Employee Id')]/ancestor::div[contains(@class,'oxd-input-group')]"
                    + "//span[contains(.,'Employee Id already exists')]");
    private final By saveButton = By.xpath("//button[@type='submit' and normalize-space()='Save']");
    private final By loadingOverlay = By.cssSelector("div.oxd-form-loader");
    private final By successToast = By.cssSelector("div.oxd-toast");
    private final By personalDetailsTitle = By.xpath("//h6[normalize-space()='Personal Details']");

    public void enterFirstName(String firstName) {
        WebElement el = driver.findElement(firstNameInput);
        el.clear();
        el.sendKeys(firstName);
    }

    public void enterLastName(String lastName) {
        WebElement el = driver.findElement(lastNameInput);
        el.clear();
        el.sendKeys(lastName);
    }

    public String getEmployeeIdBeforeSave() {
        return driver.findElement(employeeIdInput).getAttribute("value").trim();
    }

    public void enterEmployeeId(String employeeId) {
        WebElement el = driver.findElement(employeeIdInput);
        el.click();
        el.sendKeys(Keys.chord(Keys.COMMAND, "a"));
        el.sendKeys(Keys.BACK_SPACE);
        el.clear();
        el.sendKeys(employeeId);
    }

    public void clickSave() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(loadingOverlay));
        } catch (Exception ignored) {
        }
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(saveButton));
        try {
            button.click();
        } catch (Exception clickFailed) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
        }

        try {
            new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.or(
                    ExpectedConditions.urlContains("viewPersonalDetails"),
                    ExpectedConditions.visibilityOfElementLocated(successToast)
            ));
        } catch (Exception ignored) {
        }
    }

    public boolean isSaveConfirmed() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.urlContains("viewPersonalDetails"),
                    ExpectedConditions.visibilityOfElementLocated(personalDetailsTitle),
                    ExpectedConditions.visibilityOfElementLocated(successToast)
            ));
        } catch (Exception ignored) {
            // fall through to checks below
        }

        if (driver.getCurrentUrl().contains("viewPersonalDetails")) {
            return true;
        }

        if (!driver.findElements(personalDetailsTitle).isEmpty()) {
            return true;
        }

        if (!driver.findElements(successToast).isEmpty()) {
            String toastText = driver.findElement(successToast).getText();
            return toastText != null && toastText.contains("Success");
        }

        return false;
    }

    public boolean isAddEmployeeFormStillOpen() {
        return !driver.findElements(firstNameInput).isEmpty() && !driver.findElements(saveButton).isEmpty();
    }

    public boolean isEmployeeIdAlreadyExistsShown() {
        return !driver.findElements(employeeIdAlreadyExistsMessage).isEmpty();
    }
}
