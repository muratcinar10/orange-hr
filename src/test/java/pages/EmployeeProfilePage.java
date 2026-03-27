package pages;

import base.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class EmployeeProfilePage {

    private final WebDriver driver = DriverFactory.getDriver();

    private final By personalDetailsTitle = By.xpath("//h6[normalize-space()='Personal Details']");
    private final By driversLicenseInput = By.xpath("//label[contains(.,\"Driver's License Number\")]/following::input[1]");
    private final By otherIdInput = By.xpath("//label[normalize-space()='Other Id']/following::input[1]");
    private final By licenseExpiryDateInput = By.xpath("//label[contains(.,'License Expiry Date')]/following::input[1]");
    private final By dateOfBirthInput = By.xpath("//label[contains(.,'Date of Birth')]/following::input[1]");
    private final By nationalityDropdown = By.xpath("//label[contains(.,'Nationality')]/following::div[contains(@class,'oxd-select-text')][1]");
    private final By maritalStatusDropdown = By.xpath("//label[contains(.,'Marital Status')]/following::div[contains(@class,'oxd-select-text')][1]");
    private final By maleRadio = By.xpath("//label[normalize-space()='Male']/span");
    private final By saveButton = By.xpath("(//button[@type='submit' and normalize-space()='Save'])[1]");
    private final By successToast = By.cssSelector("div.oxd-toast");

    public void waitForProfilePage() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("viewPersonalDetails"),
                ExpectedConditions.visibilityOfElementLocated(personalDetailsTitle)
        ));
    }

    public void enterDriversLicense(String value) {
        WebElement el = driver.findElement(driversLicenseInput);
        el.clear();
        el.sendKeys(value);
    }

    public void enterOtherId(String value) {
        WebElement el = driver.findElement(otherIdInput);
        el.clear();
        el.sendKeys(value);
    }

    public void enterLicenseExpiryDate(String value) {
        WebElement el = driver.findElement(licenseExpiryDateInput);
        el.clear();
        el.sendKeys(value);
    }

    public void enterDateOfBirth(String value) {
        WebElement el = driver.findElement(dateOfBirthInput);
        el.clear();
        el.sendKeys(value);
    }

    public void selectNationality(String nationality) {
        driver.findElement(nationalityDropdown).click();
        driver.findElement(By.xpath("//div[@role='listbox']//span[normalize-space()='" + nationality + "']")).click();
    }

    public void selectMaritalStatus(String status) {
        driver.findElement(maritalStatusDropdown).click();
        driver.findElement(By.xpath("//div[@role='listbox']//span[normalize-space()='" + status + "']")).click();
    }

    public void selectMaleGender() {
        driver.findElement(maleRadio).click();
    }

    public void clickSave() {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(saveButton)).click();
    }

    public boolean isSuccessToastShown() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(successToast));
            return driver.findElement(successToast).getText().contains("Success");
        } catch (Exception ignored) {
            return false;
        }
    }
}
