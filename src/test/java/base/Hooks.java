package base;

import io.cucumber.java.After;
import io.cucumber.java.Before;

public class Hooks {

    @Before
    public void startSession() {
        DriverFactory.getDriver();
    }

    @After
    public void endSession() {
        DriverFactory.quitDriver();
    }
}
