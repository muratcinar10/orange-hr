package pages;

import base.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class PimPage {

    private static final String ADD_EMPLOYEE_URL =
            "https://opensource-demo.orangehrmlive.com/web/index.php/pim/addEmployee";
    private static final String EMPLOYEE_LIST_URL =
            "https://opensource-demo.orangehrmlive.com/web/index.php/pim/viewEmployeeList";

    private final WebDriver driver = DriverFactory.getDriver();

    private final By pimMenu = By.xpath("//a[contains(@class,'oxd-main-menu-item') and contains(.,'PIM')]");
    private final By addEmployee = By.xpath("//a[contains(.,'Add Employee')]");
    private final By employeeList = By.xpath("//a[contains(.,'Employee List')]");

    public void openPimMenu() {
        driver.findElement(pimMenu).click();
    }

    public void openAddEmployee() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            wait.until(ExpectedConditions.elementToBeClickable(addEmployee));
            driver.findElement(addEmployee).click();
        } catch (Exception e) {
            driver.get(ADD_EMPLOYEE_URL);
        }
    }

    public void openEmployeeList() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        try {
            wait.until(ExpectedConditions.elementToBeClickable(employeeList));
            driver.findElement(employeeList).click();
        } catch (Exception e) {
            driver.get(EMPLOYEE_LIST_URL);
        }
    }
}
