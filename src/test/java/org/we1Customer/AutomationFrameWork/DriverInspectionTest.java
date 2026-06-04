package org.we1Customer.AutomationFrameWork;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

import org.testng.annotations.Test;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

public class DriverInspectionTest {

    @Test
    public void inspectDriverApp() throws MalformedURLException, InterruptedException {

        UiAutomator2Options options = new UiAutomator2Options();
        options.setPlatformName("Android");
        options.setDeviceName("emulator-5556");
        options.setUdid("emulator-5556");
        options.setAutomationName("UiAutomator2");

        options.setAppPackage("com.we1.driver");
        options.setAppActivity("com.we1.driver.MainActivity");

        AndroidDriver driver = new AndroidDriver(
                new URL("http://127.0.0.1:4723"),
                options);

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        // Handle Popup if present
        try {
            driver.navigate().back();
            Thread.sleep(1000);
        } catch (Exception e) {
            // Ignore if no popup
        }

        System.out.println("DEBUG: Capturing Page Source...");
        System.out.println(driver.getPageSource());

        driver.quit();
    }
}
