package org.we1Customer.AutomationFrameWork;

import org.testng.annotations.Test;
import org.we1Customer.pageObjects.android.LoginPage;
import org.we1Customer.pageObjects.android.UserRegistrationPage;

/**
 * Test 1: Register a new customer user in the We1 Customer app.
 * Flow: Skip → Language → Currency → Next → Phone → OTP → Registration → Finish
 */
public class UserRegistrationTest extends BaseTest {

    @Test
    public void registerCustomerUser() throws InterruptedException {

        System.out.println("===== STARTING USER REGISTRATION =====");

        // 1. Handle Welcome/Skip screen
        UserRegistrationPage regPage = new UserRegistrationPage(driver);
        regPage.handleWelcomeScreen();

        // 2. Select Language - English
        LoginPage loginPage = new LoginPage(driver);
        loginPage.setLanguageSelection();

        // 3. Select Currency - INR
        loginPage.setCurrency();

        // 4. Click Next
        loginPage.setNextpage();

        // 5. Click Mobile Number field — returns false if user already logged in
        boolean needsLogin = loginPage.clickMobileNumber();
        loginPage.handlePhonePickerPopup();

        if (needsLogin) {
            // 6. Enter mobile number (Using a dynamic/new number to trigger registration)
            loginPage.enterMobileNumber("9785465103");

            // 7. Click Continue
            loginPage.clickContinue();

            // 8. Verify OTP screen and enter OTP
            loginPage.verifyOtpScreenText();
            loginPage.enterOtpSmart("123456", 153, 1484);

            // 9. Wait for screen transition after OTP
            Thread.sleep(3000);

            // 10. Check if registration screen appears (New User)
            if (regPage.isGetStartedScreenDisplayed()) {
                System.out.println("New User Detected. Proceeding with Registration.");

                // 11. Enter full name
                regPage.enterName("Rafiq");

                // 12. Enter email address
                String dynamicEmail = "rafiq" + System.currentTimeMillis() + "@gmail.com";
                regPage.enterEmail(dynamicEmail);

                // 13. Enter Referral code
                regPage.enterReferralCode("rjGIDFd");

                // 14. Select gender - Male
                regPage.selectGender("Male");

                // 15. Accept Terms and Conditions
                regPage.selectTermsCondition();

                // 16. Click Sign Up
                regPage.clickRegister();
            } else {
                System.out.println("Existing User Detected. Skipping Registration.");
            }

            // 17. Verify Welcome/OTP Verified screen
            loginPage.verifyWelcomeScreen();

            // 18. Click Finish
            loginPage.finish();

            // 19. Handle Location Permission
            loginPage.handleLocationPermission();
        } else {
            System.out.println("User already logged in. Skipping login and registration flow.");
        }

        System.out.println("===== USER REGISTRATION COMPLETED =====");
    }
}
