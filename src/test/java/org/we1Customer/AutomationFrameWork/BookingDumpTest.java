package org.we1Customer.AutomationFrameWork;

import org.testng.annotations.Test;
import org.we1Customer.pageObjects.android.HomePage;
import org.we1Customer.pageObjects.android.LoginPage;

public class BookingDumpTest extends BaseTest {

    // IMPORTANT: Let BaseTest open the CUSTOMER app natively this time
    @Override
    protected String getAppLocationKey() {
        return "appLocation"; // This opens the Customer App
    }

    @Override
    protected boolean isNoReset() {
        return true;
    }

    @Test
    public void dumpVehicleSelectionScreen() throws Exception {

        System.out.println("===== BOOKING DUMP TEST =====");
        Thread.sleep(5000);

        HomePage homePage = new HomePage(driver);

        try {
            homePage.clickSearch();
            driver.navigate().back();
        } catch (Exception e) {
            System.out.println("Handling login first...");
            LoginPage loginPage = new LoginPage(driver);
            if (loginPage.clickMobileNumber()) {
                loginPage.handlePhonePickerPopup();
                loginPage.enterMobileNumber("7644248710");
                loginPage.clickContinue();
                try {
                    loginPage.verifyOtpScreenText();
                } catch (Exception ex) {
                }
                loginPage.enterOtpSmart("123456", 169, 1502);
                Thread.sleep(3000);
            }
        }

        System.out.println("Selecting Transport and Auto Ride...");
        homePage.selectTransportTab();
        homePage.selectAutoRide();
        Thread.sleep(5000);

        homePage.enterPickUpLocation("Nizara BonanzaAnna Salai, Chennai");
        homePage.enterDropLocation("chepauk stadium, Wallahjah Road");
        homePage.clickConfirm();

        System.out.println("Waiting for vehicle list...");
        Thread.sleep(8000);

        System.out.println("=== PAGE SOURCE: VEHICLE SELECTION SCREEN ===");
        try {
            String source = driver.getPageSource();
            System.out.println(source);
        } catch (Exception e) {
            System.out.println("Appium getPageSource failed: " + e.getMessage());
            System.out.println("Trying ADB UI Automator Dump...");
            Runtime.getRuntime().exec("adb -s emulator-5554 shell uiautomator dump /sdcard/window_dump.xml");
            Thread.sleep(2000);
            Runtime.getRuntime().exec("adb -s emulator-5554 pull /sdcard/window_dump.xml C:\\temp\\window_dump.xml");
        }
        System.out.println("=== END PAGE SOURCE: VEHICLE SELECTION SCREEN ===");
    }
}
