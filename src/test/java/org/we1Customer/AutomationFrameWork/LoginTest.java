package org.we1Customer.AutomationFrameWork;

import org.testng.annotations.Test;
import org.we1Customer.pageObjects.android.LoginPage;
import org.we1Customer.pageObjects.android.UserRegistrationPage;

/**
 * Step 1 of E2E Suite: Customer User Registration + Logout
 *
 * New User → Register (name, email, referral, gender, T&C) → Sign Up
 * → Home screen → Profile → Manage Account → Logout
 *
 * Existing User → Login detected → test ends (nothing to do)
 *
 * NOTE: No ride booking here. RideFlowTest handles that separately.
 */
public class LoginTest extends BaseTest {

    @Test
    public void loginTest() throws InterruptedException {

        // 1. Handle welcome/splash screen
        UserRegistrationPage userregistrationpage = new UserRegistrationPage(driver);
        userregistrationpage.handleWelcomeScreen();

        // 2-4. Select Language, Currency, click Next
        LoginPage loginpage = new LoginPage(driver);
        loginpage.setLanguageSelection();
        loginpage.setCurrency();
        loginpage.setNextpage();

        // 5. Enter mobile number (only if not already logged in)
        boolean needsLogin = loginpage.clickMobileNumber();

        if (needsLogin) {
            // DIAGNOSTIC: dump what's on screen right after clicking Mobile Number
            try {
                Thread.sleep(2000);
            } catch (Exception ignored) {
            }
            loginpage.takeScreenshot("LoginTest", "AfterClickMobileNumber");
            System.out.println("PAGE_SOURCE_AFTER_CLICK_MOBILE: "
                    + driver.getPageSource().substring(0, Math.min(1500, driver.getPageSource().length())));

            loginpage.handlePhonePickerPopup();
            loginpage.enterMobileNumber("9155341731");

            // 6. Click Continue
            loginpage.clickContinue();

            // 7. Enter OTP
            loginpage.verifyOtpScreenText();
            loginpage.enterOtpSmart("123456", 169, 1502);

            // 8. Wait for screen transition after OTP
            Thread.sleep(1500);
        }

        if (userregistrationpage.isGetStartedScreenDisplayed()) {
            // ─────────────────────────────────────────────────────────────────────────
            // NEW USER PATH: Register → Home → Logout
            // ─────────────────────────────────────────────────────────────────────────
            System.out.println("=== NEW USER DETECTED ===");

            // 9. Fill registration form
            userregistrationpage.enterName("ismail");
            String dynamicEmail = "ismail" + System.currentTimeMillis() + "@gmail.com";
            userregistrationpage.enterEmail(dynamicEmail);
            userregistrationpage.enterReferralCode("zLu32iR");
            userregistrationpage.selectGender("Male");
            userregistrationpage.selectTermsCondition();
            userregistrationpage.clickRegister();

            // 10. Reach Home screen after registration
            loginpage.verifyWelcomeScreen();
            loginpage.takeScreenshot("LoginTest", "NewUser_Registered");
            loginpage.handleLocationPermission();

            // 11. Profile → Manage Account → Logout (NEW USER ONLY)
            org.we1Customer.pageObjects.android.ProfilePage profilePage = new org.we1Customer.pageObjects.android.ProfilePage(
                    driver);

            profilePage.clickProfileTab();
            profilePage.clickManageAccount();
            profilePage.clickLogout();
            profilePage.confirmLogout();

            loginpage.takeScreenshot("LoginTest", "NewUser_Logout");
            System.out.println("=== NEW USER REGISTRATION + LOGOUT COMPLETED ===");

        } else {
            // ─────────────────────────────────────────────────────────────────────────
            // EXISTING USER PATH: Already registered — nothing to register
            // ─────────────────────────────────────────────────────────────────────────
            System.out.println("=== EXISTING USER DETECTED — Registration already done ===");
            loginpage.takeScreenshot("LoginTest", "ExistingUser_AlreadyRegistered");
        }

        System.out.println("===== LOGIN TEST COMPLETED =====");
    }

}
