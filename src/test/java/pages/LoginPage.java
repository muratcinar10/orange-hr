package pages;

import base.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {

    private static final String LOGIN_URL =
            "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";

    private final WebDriver driver = DriverFactory.getDriver();

    private final By usernameInput = By.name("username");
    private final By passwordInput = By.name("password");
    private final By loginButton = By.cssSelector("button[type='submit']");
    private final By userMenu = By.cssSelector(".oxd-userdropdown-name");
    private final By logoutButton = By.xpath("//a[normalize-space()='Logout']");
    private final By dashboardTitle = By.xpath("//h6[normalize-space()='Dashboard']");
    private final By invalidCredentials = By.xpath("//p[contains(.,'Invalid credentials')]");
    private final By passwordPopupText = By.xpath("//*[contains(.,'Şifrenizi değiştirin')]");
    private final By passwordPopupCloseXButton = By.xpath(
            "//div[contains(@class,'oxd-dialog-container')]//button[contains(@class,'oxd-dialog-close-button') or @aria-label='Close' or .//*[contains(@class,'bi-x')]]");
    private final By passwordPopupTamamButton = By.xpath("//button[normalize-space()='Tamam']");

    private final By requiredUnderUsername = By.xpath(
            "//input[@name='username']/ancestor::div[contains(@class,'oxd-input-group')]"
                    + "//span[contains(@class,'oxd-input-field-error-message') and normalize-space()='Required']");
    private final By requiredUnderPassword = By.xpath(
            "//input[@name='password']/ancestor::div[contains(@class,'oxd-input-group')]"
                    + "//span[contains(@class,'oxd-input-field-error-message') and normalize-space()='Required']");

    public void open() {
        driver.get(LOGIN_URL);
        dismissBlockingPopupIfPresent();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput));
    }

    private void dismissBlockingPopupIfPresent() {
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(2));
        try {
            shortWait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(usernameInput),
                    ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(.,'Şifrenizi değiştirin')]")),
                    ExpectedConditions.presenceOfElementLocated(By.xpath("//button[contains(.,'Not now') or contains(.,'Şimdi değil')]"))
            ));
        } catch (Exception ignored) {
            // Continue with best-effort close actions below.
        }

        if (!driver.findElements(usernameInput).isEmpty()) {
            return;
        }

        for (WebElement button : driver.findElements(By.xpath(
                "//button[contains(.,'Not now') or contains(.,'Şimdi değil') or contains(.,'Kapat') or @aria-label='Close']"))) {
            try {
                if (button.isDisplayed()) {
                    button.click();
                    break;
                }
            } catch (Exception ignored) {
            }
        }

        try {
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        } catch (Exception ignored) {
        }
    }

    public void clearUsername() {
        WebElement el = waitForField(usernameInput);
        el.click();
        el.sendKeys(Keys.chord(Keys.COMMAND, "a"));
        el.sendKeys(Keys.BACK_SPACE);
    }

    public void clearPassword() {
        WebElement el = waitForField(passwordInput);
        el.click();
        el.sendKeys(Keys.chord(Keys.COMMAND, "a"));
        el.sendKeys(Keys.BACK_SPACE);
    }

    public void enterUsername(String value) {
        WebElement el = waitForField(usernameInput);
        el.clear();
        el.sendKeys(value);
    }

    public void enterPassword(String value) {
        WebElement el = waitForField(passwordInput);
        el.clear();
        el.sendKeys(value);
    }

    public void clickLogin() {
        driver.findElement(loginButton).click();
    }

    public void logout() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.elementToBeClickable(userMenu)).click();
        wait.until(ExpectedConditions.elementToBeClickable(logoutButton)).click();
    }

    public boolean isRequiredUnderUsernameShown() {
        return !driver.findElements(requiredUnderUsername).isEmpty();
    }

    public boolean isRequiredUnderPasswordShown() {
        return !driver.findElements(requiredUnderPassword).isEmpty();
    }

    public boolean isInvalidCredentialsShown() {
        return !driver.findElements(invalidCredentials).isEmpty();
    }

    public boolean isDashboardShown() {
        return !driver.findElements(dashboardTitle).isEmpty();
    }

    public boolean isLoginScreenShown() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(usernameInput));
            return !driver.findElements(loginButton).isEmpty();
        } catch (Exception ignored) {
            return false;
        }
    }

    public boolean isDashboardShownWithPopupRetry() {
        if (isDashboardShown()) {
            return true;
        }

        System.out.println("Dashboard not visible, checking popup again.");
        boolean popupGone = handleTamamPopupIfPresent();
        if (!popupGone) {
            return false;
        }

        System.out.println("Popup handled during post-login check.");
        System.out.println("Retrying dashboard visibility check.");
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(dashboardTitle));
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    public boolean handlePasswordPopupIfPresent() {
        return handleTamamPopupIfPresent();
    }

    private WebElement waitForField(By field) {
        return new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(field));
    }

    private boolean handleTamamPopupIfPresent() {
        try {
            boolean popupDetected = !driver.findElements(passwordPopupText).isEmpty();
            if (!popupDetected) {
                return false;
            }

            System.out.println("Popup detected.");

            if (!driver.findElements(passwordPopupCloseXButton).isEmpty()) {
                WebElement closeButton = driver.findElement(passwordPopupCloseXButton);
                if (closeButton.isDisplayed()) {
                    System.out.println("Tried clicking popup close X.");
                    closeButton.click();
                    if (didPopupDisappear(Duration.ofSeconds(2))) {
                        System.out.println("Popup disappeared after X.");
                        return true;
                    }
                }
            }

            System.out.println("X did not close popup, trying ESC.");
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
            if (didPopupDisappear(Duration.ofSeconds(2))) {
                System.out.println("Popup disappeared after ESC.");
                return true;
            }

            System.out.println("ESC did not close popup, trying Tamam.");

            if (driver.findElements(passwordPopupTamamButton).isEmpty()) {
                return false;
            }
            WebElement btn = driver.findElement(passwordPopupTamamButton);
            if (!btn.isDisplayed()) {
                return false;
            }
            btn.click();

            if (didPopupDisappear(Duration.ofSeconds(3))) {
                System.out.println("Popup disappeared after Tamam.");
                return true;
            }
            return false;
        } catch (Exception ignored) {
            return false;
        }
    }

    private boolean didPopupDisappear(Duration timeout) {
        try {
            new WebDriverWait(driver, timeout)
                    .until(ExpectedConditions.invisibilityOfElementLocated(passwordPopupText));
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }
}
