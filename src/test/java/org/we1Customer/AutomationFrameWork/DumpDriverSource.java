package org.we1Customer.AutomationFrameWork;

import org.testng.annotations.Test;
import io.appium.java_client.InteractsWithApps;

public class DumpDriverSource extends BaseTest {

    @Override
    protected boolean isNoReset() {
        return true;
    }

    @Override
    protected String getAppLocationKey() {
        return "driverAppLocation";
    }

    @Test
    public void dumpSource() throws InterruptedException {
        System.out.println("Starting Driver App Source Dump...");
        
        // Wait for Mobile Number field
        Thread.sleep(8000);
        try {
            driver.findElement(io.appium.java_client.AppiumBy.accessibilityId("Mobile Number")).click();
            System.out.println("Clicked Mobile Number.");
            Thread.sleep(2000);
            
            // Handle google popup if any
            System.out.println("Tapping to dismiss google popup if presents...");
            new org.openqa.selenium.interactions.Actions(driver)
                .moveByOffset(100, 100).click().perform();
            Thread.sleep(1000);
            
            // Enter mobile number
            driver.findElement(io.appium.java_client.AppiumBy.className("android.widget.EditText")).sendKeys("7854513582");
            System.out.println("Entered Mobile Number.");
            
            // Hide keyboard
            try { driver.executeScript("mobile: hideKeyboard"); } catch (Exception e) {}
            Thread.sleep(3000);
        } catch (Exception e) {
            System.out.println("Error interacting with Mobile Number: " + e.getMessage());
        }

        System.out.println("DRIVER_LOGIN_SOURCE_START");
        System.out.println(driver.getPageSource());
        System.out.println("DRIVER_LOGIN_SOURCE_END");
    }
}
