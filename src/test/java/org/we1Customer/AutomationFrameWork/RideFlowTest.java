package org.we1Customer.AutomationFrameWork;

import org.testng.annotations.Test;
import org.we1Customer.pageObjects.android.DriverPage;
import org.we1Customer.pageObjects.android.HomePage;
import org.we1Customer.pageObjects.android.LoginPage;
import org.we1Customer.pageObjects.android.UserRegistrationPage;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.WebElement;

public class RideFlowTest extends BaseTest {

    // Customer App uses the default "appLocation" (local system)
    // Driver App session is created separately via initRemoteDriver()

    @Override
    protected boolean isNoReset() {
        return false; // Keep customer app state
    }

    @Test
    public void userBookRideAndDriverAccept() throws InterruptedException {

        System.out.println("===== STARTING RIDE FLOW =====");

        // ─── STEP 1: Init Driver App on second device/session ────────────────
        try {
            System.out.println("Initializing Driver App session (second device) ...");
            initRemoteDriver();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize remote Driver session. Check remoteServerUrl/remoteUdid.",
                    e);
        }

        // ─── STEP 2: Driver App — Login & Go Online ───────────────────────────
        System.out.println("Setting up Driver App");

        DriverPage driverPage = new DriverPage(remoteDriver);

        // Handle Agree popup
        try {
            java.util.List<WebElement> agreeBtns = remoteDriver
                    .findElements(AppiumBy.xpath("//*[@content-desc='Agree' or @text='Agree']"));
            if (agreeBtns.size() > 0) {
                agreeBtns.get(0).click();
                Thread.sleep(1000);
            }
        } catch (Exception e) {
        }

        driverPage.handleUpdatePopup();

        LoginPage driverLoginPage = new LoginPage(remoteDriver);

        try {
            driverLoginPage.setLanguageSelection();
            driverLoginPage.setCurrency();
            driverLoginPage.setNextpage();
        } catch (Exception e) {
        }

        boolean driverNeedsLogin = driverLoginPage.clickMobileNumber();

        if (driverNeedsLogin) {
            driverLoginPage.handlePhonePickerPopup();
            driverLoginPage.enterMobileNumber("7854113582");
            driverLoginPage.clickContinue();
            driverLoginPage.verifyOtpScreenText();
            // For remoteDriver (second PC) ADB from this machine may not see the device.
            // Use Appium's mobile:type (remote-safe) instead of local adb input.
            driverLoginPage.enterOtpSmart("123456");
            driverLoginPage.clickVerify();
            Thread.sleep(3000);
            driverLoginPage.verifyWelcomeScreen();
            driverLoginPage.finish();
            driverLoginPage.handleLocationPermission();
        }

        // driverPage.checkAndClearActiveRide();
        driverPage.clickGoOnline();
        // driverPage.selectAutoService();

        Thread.sleep(5000);

        // ─── STEP 3: Customer App — Login & Book Ride ────────────────────────
        System.out.println("Setting up Customer App");

        try {
            if (driver.isDeviceLocked()) {
                System.out.println("DEBUG: PC A emulator went to sleep! Sending hardware Wake-Up signal...");
                driver.unlockDevice();
            }
        } catch (Exception e) {
        }

        // Give the Customer App enough time to render its first UI frame on a hard cold
        // boot.
        // Otherwise, the findElements checks will instantly return false and the script
        // will mistakenly assume the app is logged in!
        Thread.sleep(8000);

        LoginPage loginPage = new LoginPage(driver);
        UserRegistrationPage regPage = new UserRegistrationPage(driver);
        HomePage homePage = new HomePage(driver);

        // BOTH apps have the Data Privacy 'Agree' and 'Intro Skip' modals!
        loginPage.handleLaunchScreens();

        regPage.handleWelcomeScreen();
        loginPage.setLanguageSelection();
        loginPage.setCurrency();
        loginPage.setNextpage();

        boolean needsLogin = loginPage.clickMobileNumber();

        if (needsLogin) {
            loginPage.handlePhonePickerPopup();
            loginPage.enterMobileNumber("7644248710");
            loginPage.clickContinue();
            loginPage.verifyOtpScreenText();
            // Customer app runs on local driver session, so ADB typing is most reliable!
            loginPage.enterOtpSmart("123456", 153, 1484);
            loginPage.clickVerify();
            Thread.sleep(3000);

            if (regPage.isGetStartedScreenDisplayed()) {
                regPage.enterName("Rafiq");
                String email = "rafiq" + System.currentTimeMillis() + "@gmail.com";
                regPage.enterEmail(email);
                regPage.enterReferralCode("rjGIDFd");
                regPage.selectGender("Male");
                regPage.selectTermsCondition();
                regPage.clickRegister();
            }

            loginPage.verifyWelcomeScreen();
            loginPage.finish();
            loginPage.handleLocationPermission();
            Thread.sleep(2000);
        }

        // ─── STEP 4: Customer Books Ride ─────────────────────────────────────
        System.out.println("Booking Ride on Customer App");

        homePage.selectTransportTab();
        homePage.selectAutoRide();
        Thread.sleep(5000);

        homePage.enterPickUpLocation(
                "Nizara BonanzaAnna Salai, Chennai, Tamil Nadu 600002");
        homePage.enterDropLocation(
                "chepauk stadium, Wallahjah Road, PWD Estate, Chepauk, Triplicane, Chennai, Tamil Nadu, India");
        homePage.clickConfirm();
        homePage.selectAutoFromList();
        homePage.clickRideNow();

        System.out.println("Ride Requested — waiting for driver to receive notification");
        Thread.sleep(5000);

        // ─── STEP 5: Driver Accepts Ride ─────────────────
        System.out.println("Driver App: Waiting for ride notification");
        Thread.sleep(15000);

        driverPage = new DriverPage(remoteDriver);
        driverPage.handleUpdatePopup();
        driverPage.acceptRide();

        System.out.println("Driver App: Confirming arrival");
        Thread.sleep(3000);
        driverPage.clickArrived();
        driverPage.confirmArrivedYes();

        // ─── STEP 6: Get OTP from Database ───────────────────────────────
        System.out.println("Wait for Driver confirmation and fetching OTP from DB...");
        Thread.sleep(3000);

        homePage = new HomePage(driver);
        String otp = DatabaseHelper.getLatestRideOtp();
        System.out.println("OTP = " + otp);

        // ─── STEP 7: Driver Starts Ride with OTP ────────────────────────────
        System.out.println("Driver App: Entering OTP and starting ride");

        driverPage = new DriverPage(remoteDriver);
        if (otp != null && !otp.isEmpty()) {
            driverPage.enterOTP(otp);
        }

        driverPage.clickStartRide();
        System.out.println("Ride Started");
        Thread.sleep(5000);

        // ─── STEP 8: End Ride ────────────────────────────────────────────────
        driverPage.clickEndRide();
        driverPage.clickCollectPayment();

        System.out.println("Ride Completed");
        System.out.println("===== RIDE FLOW COMPLETED =====");
    }
}