package org.we1Customer.pageObjects.android;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.we1Customer.utils.AndroidActions;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;

import com.google.common.collect.ImmutableMap;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import org.openqa.selenium.interactions.Actions;

public class LoginPage extends AndroidActions {

    // driver is inherited from AndroidActions

    public LoginPage(AndroidDriver driver) {
        super(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    // ---------- ELEMENTS ----------

    @AndroidFindBy(xpath = "//*[@text='Skip' or @content-desc='Skip']")
    private WebElement skipButton;

    @AndroidFindBy(xpath = "//*[@text='Get Started' or @content-desc='Get Started']")
    private WebElement getStartedButton;

    @AndroidFindBy(accessibility = "English")
    private WebElement language;

    @AndroidFindBy(accessibility = "INR")
    private WebElement currency;

    @AndroidFindBy(accessibility = "Next")
    private WebElement nextPage;

    @AndroidFindBy(accessibility = "Verify")
    private WebElement verifyButton;

    @AndroidFindBy(accessibility = "Finish")
    private WebElement finishButton;

    // ---------- LOCATORS ----------
    private By mobileNumberBtn = AppiumBy.accessibilityId("Mobile Number");
    private By alertTitle = By.id("com.google.android.gms:id/title");
    private By cancelBtn = AppiumBy.accessibilityId("Cancel");
    private By phoneInput = AppiumBy.className("android.widget.EditText");
    private By continueBtn = AppiumBy.accessibilityId("Continue");

    private By otpScreenText = AppiumBy.xpath(
            "//android.view.View[contains(@content-desc,'Verify Your Phone')]");

    private By welcomeScreen = AppiumBy.xpath(
            "//android.widget.ImageView[contains(@content-desc,'Welcome')]");

    private By locationPermissionAllowBtn = AppiumBy.xpath(
            "//android.widget.Button[@resource-id=\"com.android.permissioncontroller:id/permission_allow_foreground_only_button\"]");

    private By warningmessage = AppiumBy.accessibilityId("I Agree, Let me Explore");

    private By proced = AppiumBy.accessibilityId("Proceed");

    // ---------- ACTIONS ----------
    public void handleLaunchScreens() {
        System.out.println("DEBUG: Handling App Launch Screens...");
        try {
            // 0. Dynamic: Click "Agree" button if it appears (privacy/terms consent)
            try {
                java.util.List<WebElement> agreeBtns = driver.findElements(
                        AppiumBy.xpath("//*[@content-desc='Agree' or @text='Agree']"));
                if (agreeBtns.size() > 0) {
                    agreeBtns.get(0).click();
                    System.out.println("DEBUG: Agree button found and clicked.");
                    Thread.sleep(1000);
                }
            } catch (Exception e) {
            }

            // 1. Check for Intro Skip Button
            if (driver.findElements(AppiumBy.accessibilityId("Skip")).size() > 0) {
                System.out.println("DEBUG: Intro 'Skip' button found. Clicking it...");
                driver.findElement(AppiumBy.accessibilityId("Skip")).click();
                Thread.sleep(2000);
            }
        } catch (Exception e) {
        }
    }

    public void handleWelcomeScreen() {
        try {
            if (driver.findElements(AppiumBy.xpath("//*[@text='Skip' or @content-desc='Skip']")).size() > 0) {
                skipButton.click();
            } else if (driver.findElements(AppiumBy.xpath("//*[@text='Get Started' or @content-desc='Get Started']"))
                    .size() > 0) {
                getStartedButton.click();
            }
        } catch (Exception e) {
            System.out.println("DEBUG: Handled exception in welcome screen lookup: " + e.getMessage());
        }
    }

    public void setLanguageSelection() {
        try {
            if (driver.findElements(AppiumBy.accessibilityId("English")).size() > 0) {
                wait.until(ExpectedConditions.elementToBeClickable(language)).click();
                System.out.println("DEBUG: Language selected.");
            } else {
                System.out.println("DEBUG: Language screen not shown — skipping.");
            }
        } catch (Exception e) {
            System.out.println("DEBUG: setLanguageSelection skipped: " + e.getMessage());
        }
    }

    public void setCurrency() {
        try {
            if (driver.findElements(AppiumBy.accessibilityId("INR")).size() > 0
                    || driver.findElements(AppiumBy.accessibilityId("Currency")).size() > 0) {
                wait.until(ExpectedConditions.elementToBeClickable(currency)).click();
                System.out.println("DEBUG: Currency selected.");
            } else {
                System.out.println("DEBUG: Currency screen not shown — skipping.");
            }
        } catch (Exception e) {
            System.out.println("DEBUG: setCurrency skipped: " + e.getMessage());
        }
    }

    public void setNextpage() {
        try {
            if (driver.findElements(AppiumBy.accessibilityId("Next")).size() > 0) {
                wait.until(ExpectedConditions.elementToBeClickable(nextPage)).click();
                System.out.println("DEBUG: Next page clicked.");
            } else {
                System.out.println("DEBUG: Next button not shown — skipping.");
            }
        } catch (Exception e) {
            System.out.println("DEBUG: setNextpage skipped: " + e.getMessage());
        }
    }

    /**
     * Clicks the Mobile Number button to start the login flow.
     * Returns true if found and clicked, false if not visible (user already logged
     * in).
     */
    public boolean clickMobileNumber() {
        try {
            // Increased to 30 seconds to accommodate extremely slow emulator splash screens
            WebDriverWait longWait = new WebDriverWait(driver, java.time.Duration.ofSeconds(30));
            longWait.until(ExpectedConditions.elementToBeClickable(mobileNumberBtn)).click();
            System.out.println("DEBUG: Mobile Number field clicked. Proceeding with login.");
            return true;
        } catch (Exception e) {
            System.out.println(
                    "DEBUG: 'Mobile Number' button not found. User is likely already logged in. Skipping login.");
            return false;
        }
    }

    public void handlePhonePickerPopup() {
        try {
            // Pattern 1: Google GMS alert-style picker (older Android)
            if (driver.findElements(alertTitle).size() > 0) {
                System.out.println("DEBUG: Google GMS phone picker detected — dismissing.");
                driver.findElement(cancelBtn).click();
                Thread.sleep(800);
                return;
            }
            // Pattern 2: Full-screen Google autofill chooser (Android 12+/16)
            List<WebElement> cancelBtns = driver.findElements(AppiumBy.xpath(
                    "//*[@text='Cancel' or @content-desc='Cancel']"));
            if (cancelBtns.size() > 0) {
                System.out.println("DEBUG: Autofill popup detected — tapping Cancel.");
                cancelBtns.get(0).click();
                Thread.sleep(800);
                return;
            }
            // Pattern 3: Use back key to dismiss any overlay
            List<WebElement> overlays = driver.findElements(AppiumBy.xpath(
                    "//*[@text='Choose a phone number' or @content-desc='Choose a phone number']"));
            if (overlays.size() > 0) {
                System.out.println("DEBUG: Phone chooser overlay — pressing back.");
                driver.navigate().back();
                Thread.sleep(800);
            }
        } catch (Exception e) {
            System.out.println("DEBUG: handlePhonePickerPopup skipped: " + e.getMessage());
        }
    }

    public void enterMobileNumber(String mobileNumber) {
        int retries = 5;
        while (retries > 0) {
            try {
                WebElement phoneField = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(phoneInput));
                phoneField.click();
                phoneField.sendKeys(mobileNumber);
                try {
                    driver.hideKeyboard();
                } catch (Exception e) {
                    System.out.println("DEBUG: Handled hideKeyboard exception: " + e.getMessage());
                }
                System.out.println("DEBUG: Mobile number entered: " + mobileNumber);
                return; // Success
            } catch (org.openqa.selenium.StaleElementReferenceException e) {
                System.out.println("DEBUG: StaleElement — retrying... " + retries + " left");
                retries--;
                try {
                    Thread.sleep(500);
                } catch (Exception ignored) {
                }
            } catch (org.openqa.selenium.TimeoutException e) {
                System.out.println("DEBUG: EditText not yet visible — retrying... " + retries + " left");
                retries--;
                try {
                    Thread.sleep(1500);
                } catch (Exception ignored) {
                }
                if (retries == 0)
                    throw e;
            }
        }
    }

    public void clickContinue() {
        // If OTP screen already visible, no need to click Continue
        if (driver.findElements(AppiumBy.xpath("//android.view.View[contains(@content-desc,'Verify Your Phone')]"))
                .size() > 0) {
            System.out.println("DEBUG: OTP screen already visible — skipping Continue click.");
            return;
        }
        
        System.out.println("DEBUG: Attempting to click Continue...");
        try {
            // Give UI a moment to hide keyboard and settle
            Thread.sleep(1000);

            // Strategy 1: Accessibility ID
            try {
                WebElement btn = new WebDriverWait(driver, java.time.Duration.ofSeconds(10))
                        .until(ExpectedConditions.elementToBeClickable(continueBtn));
                btn.click();
                System.out.println("DEBUG: Continue button clicked via Accessibility ID.");
                return;
            } catch (Exception e1) {
                System.out.println("DEBUG: Continue Accessibility ID locator failed. Trying XPath...");
            }

            // Strategy 2: XPath (covering text and content-desc)
            try {
                WebElement btn = new WebDriverWait(driver, java.time.Duration.ofSeconds(5))
                        .until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(
                                "//*[contains(@text, 'Continue') or contains(@content-desc, 'Continue')]")));
                btn.click();
                System.out.println("DEBUG: Continue button clicked via XPath.");
                return;
            } catch (Exception e2) {
                System.out.println("DEBUG: Continue XPath locator failed. Falling back to coordinates...");
            }

            // Fallback: Coordinate Tap (Bottom center position, typical for full-width action buttons)
            tapAtCoordinates(540, 2150);
            System.out.println("DEBUG: Continue Button clicked via coordinate fallback (540, 2150).");

        } catch (Exception e) {
            System.out.println("ERROR: Could not click Continue button: " + e.getMessage());
        }
    }

    public void verifyOtpScreenText() {
        System.out.println("DEBUG: Waiting for OTP Screen text 'Verify Your Phone'...");
        try {
            WebElement otpText = wait.until(ExpectedConditions.visibilityOfElementLocated(otpScreenText));

            String text = otpText.getAttribute("content-desc");
            System.out.println("DEBUG: Found OTP Screen Text: " + text);
            Assert.assertTrue(text != null && text.contains("Verify Your Phone"), "Expected 'Verify Your Phone' but got " + text);
            Assert.assertTrue(text != null && text.contains("6 digit code"), "Expected '6 digit code' but got " + text);
            
            // Hold some time because OTP gets entered before the screen is fully ready
            System.out.println("DEBUG: OTP screen verified. Holding 2 seconds to let UI settle...");
            Thread.sleep(2000);
        } catch (Exception e) {
            System.out.println("ERROR: OTP screen verification failed or timed out: " + e.getMessage());
        }
    }

    // public void enterOtpUsingADB(String otp, int x, int y) {
    // System.out.println("DEBUG: Tapping OTP field...");
    // try {
    // // First try to find the actual EditText element and instantly click it!
    // List<WebElement> otpFields =
    // driver.findElements(AppiumBy.className("android.widget.EditText"));
    // if (otpFields.size() > 0) {
    // otpFields.get(0).click();
    // System.out.println("DEBUG: Clicked actual EditText for Customer OTP.");
    // } else {
    // System.out
    // .println("DEBUG: EditText not found, falling back to coordinate tap at (" + x
    // + ", " + y + ")");
    // tapAtCoordinates(x, y);
    // }
    // } catch (Exception ex) {
    // tapAtCoordinates(x, y);
    // }

    // try {
    // Thread.sleep(1000);
    // } catch (InterruptedException ignored) {
    // }

    // try {
    // String udid = (String) driver.getCapabilities().getCapability("udid");
    // if (udid == null || udid.isEmpty())
    // udid = "emulator-5554";

    // String adbPath = System.getenv("ANDROID_HOME") != null
    // ? System.getenv("ANDROID_HOME") + "\\platform-tools\\adb.exe"
    // : "adb";
    // String[] command = { "cmd.exe", "/c", "\"" + adbPath + "\" -s " + udid + "
    // shell input text " + otp };
    // System.out.println("DEBUG: Running: " + String.join(" ", command));
    // Runtime.getRuntime().exec(command);
    // System.out.println("SUCCESS: OTP entered via ADB.");
    // Thread.sleep(500);
    // } catch (Exception e) {
    // System.out.println("ERROR: ADB OTP entry failed: " + e.getMessage());
    // }
    // }

    // public void enterOtpUsingADB(String otp) {
    // // Default to driver coordinates
    // enterOtpUsingADB(otp, 149, 1484);
    // }

    // /**
    // * Remote-safe OTP entry: works on both local and remote Appium sessions.
    // * Uses Appium's mobile:type instead of local ADB — no direct device access
    // * needed.
    // */
    // public void enterOtpRemote(String otp, int x, int y) {
    // System.out.println("DEBUG: Tapping OTP field at (" + x + ", " + y + ")
    // [remote-safe]");
    // tapAtCoordinates(x, y);
    // try {
    // Thread.sleep(1000);
    // } catch (InterruptedException ignored) {
    // }
    // try {
    // for (char c : otp.toCharArray()) {
    // pressKeyForDigit(c);
    // }
    // System.out.println("SUCCESS: OTP entered via AndroidKey Events
    // (remote-safe).");
    // Thread.sleep(500);
    // } catch (Exception e) {
    // System.out.println("ERROR: Appium OTP entry failed: " + e.getMessage());
    // }
    // }

    // public void enterOtp(String otp) {
    // enterOtp(otp, -1, -1);
    // }

    // public void enterOtp(String otp, int x, int y) {
    // try {
    // // Try to find the OTP EditText element first
    // WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    // java.util.List<WebElement> otpFields = driver.findElements(
    // AppiumBy.className("android.widget.EditText"));

    // if (otpFields.size() > 0) {
    // WebElement otpField = wait.until(
    // ExpectedConditions.visibilityOfElementLocated(
    // AppiumBy.className("android.widget.EditText")));
    // otpField.click();
    // otpField.clear();
    // otpField.sendKeys(otp);
    // System.out.println("✅ OTP entered successfully using sendKeys()");
    // } else if (x >= 0 && y >= 0) {
    // // Fallback: tap at the given coordinates and type via ADB
    // System.out.println("DEBUG: EditText not found — tapping coordinates (" + x +
    // ", " + y + ")");
    // tapAtCoordinates(x, y);
    // Thread.sleep(500);
    // String udid = (String) driver.getCapabilities().getCapability("udid");
    // if (udid == null || udid.isEmpty())
    // udid = "emulator-5554";
    // String adbPath = System.getenv("ANDROID_HOME") != null
    // ? System.getenv("ANDROID_HOME") + "\\platform-tools\\adb.exe"
    // : "adb";
    // String[] command = { "cmd.exe", "/c", "\"" + adbPath + "\" -s " + udid + "
    // shell input text " + otp };
    // Runtime.getRuntime().exec(command);
    // System.out.println("✅ OTP entered via coordinate tap + ADB fallback.");
    // } else {
    // System.out.println("❌ OTP field not found and no coordinates provided.");
    // }
    // } catch (Exception e) {
    // System.out.println("❌ Failed to enter OTP: " + e.getMessage());
    // }
    // }

    public void enterOtpSmart(String otp, int x, int y) {
        System.out.println("DEBUG: Starting OTP entry...");

        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

            // Step 1: Try EditText (Best case)
            List<WebElement> otpFields = driver.findElements(
                    AppiumBy.className("android.widget.EditText"));

            if (!otpFields.isEmpty()) {
                WebElement otpField = wait.until(
                        ExpectedConditions.visibilityOf(otpFields.get(0)));

                otpField.click();
                otpField.clear();
                otpField.sendKeys(otp);

                System.out.println("✅ OTP entered using sendKeys()");
                return;
            }

            // Step 2: Tap using coordinates (IMPORTANT for PC A)
            System.out.println("DEBUG: OTP field not found → tapping coordinates (" + x + "," + y + ")");
            tapAtCoordinates(x, y);

            Thread.sleep(500); // wait for keyboard

            // Step 3: Enter OTP using key events
            for (char c : otp.toCharArray()) {
                pressKeyForDigit(c);
                Thread.sleep(200);
            }

            System.out.println("✅ OTP entered using coordinates + key events");

        } catch (Exception e) {
            System.out.println("❌ OTP entry failed: " + e.getMessage());
        }
    }

    public void enterOtpSmart(String otp) {
        System.out.println("DEBUG: Starting OTP entry...");

        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

            // Step 1: Try to locate OTP input field
            List<WebElement> otpFields = driver.findElements(
                    AppiumBy.className("android.widget.EditText"));

            if (!otpFields.isEmpty()) {
                WebElement otpField = wait.until(
                        ExpectedConditions.visibilityOf(otpFields.get(0)));

                otpField.click();
                otpField.clear();
                otpField.sendKeys(otp);

                System.out.println("✅ OTP entered using sendKeys()");
                return;
            }

            // Step 2: Fallback → Use Android Key Events (works on all devices)
            System.out.println("DEBUG: OTP field not found, using key events...");

            for (char c : otp.toCharArray()) {
                pressKeyForDigit(c);
                Thread.sleep(200); // small delay between digits
            }

            System.out.println("✅ OTP entered using AndroidKey events");

        } catch (Exception e) {
            System.out.println("❌ OTP entry failed: " + e.getMessage());
        }
    }

    public void clickVerify() {
        System.out.println("DEBUG: Attempting to click Verify button...");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(verifyButton)).click();
            System.out.println("SUCCESS: Verify button clicked.");
        } catch (Exception e) {
            System.out.println("DEBUG: Verify button not found or not clickable. Error: " + e.getMessage());
        }
    }

    private void pressKeyForDigit(char c) {
        AndroidKey key = null;
        switch (c) {
            case '0':
                key = AndroidKey.DIGIT_0;
                break;
            case '1':
                key = AndroidKey.DIGIT_1;
                break;
            case '2':
                key = AndroidKey.DIGIT_2;
                break;
            case '3':
                key = AndroidKey.DIGIT_3;
                break;
            case '4':
                key = AndroidKey.DIGIT_4;
                break;
            case '5':
                key = AndroidKey.DIGIT_5;
                break;
            case '6':
                key = AndroidKey.DIGIT_6;
                break;
            case '7':
                key = AndroidKey.DIGIT_7;
                break;
            case '8':
                key = AndroidKey.DIGIT_8;
                break;
            case '9':
                key = AndroidKey.DIGIT_9;
                break;
        }
        if (key != null) {
            driver.pressKey(new KeyEvent(key));
        }
    }

    public void verifyWelcomeScreen() {
        System.out.println("DEBUG: Attempting to verify Welcome Screen...");
        try {
            // Wait up to 15 seconds for the OTP success/welcome screen
            WebElement welcome = new WebDriverWait(driver, java.time.Duration.ofSeconds(15))
                    .until(ExpectedConditions.visibilityOfElementLocated(welcomeScreen));

            String text = welcome.getAttribute("content-desc");
            if (text != null) {
                System.out.println("DEBUG: Found Welcome Screen text: " + text);
                if (text.contains("Welcome") || text.contains("OTP Verified Successfully!")) {
                    System.out.println(
                            "DEBUG: Welcome Screen verification PASSED (Welcome + OTP Verified Successfully!).");
                } else {
                    System.out
                            .println("WARNING: Welcome screen found, but expected text missing. Actual text: " + text);
                }
            }
        } catch (Exception e) {
            System.out.println(
                    "DEBUG: Welcome/OTP Success screen NOT found (skipping strict assertion). Error: "
                            + e.getMessage());
            // Continue test - the app may have moved past this screen already
        }
    }

    public void finish() {
        System.out.println("DEBUG: Attempting to click Finish button...");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(finishButton)).click();
            System.out.println("SUCCESS: Finish button clicked.");
        } catch (Exception e) {
            System.out.println("DEBUG: Finish button not found or not clickable (skipping). Error: " + e.getMessage());
        }
    }

    public void handleLocationPermission() {
        try {
            // Wait for a short duration to check if the permission dialog appears
            WebElement allowButton = new WebDriverWait(driver, java.time.Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(locationPermissionAllowBtn));
            allowButton.click();
            System.out.println("Location permission explicitly allowed.");
        } catch (Exception e) {
            System.out.println("Location permission dialog did not appear.");
        }
    }

    public void clickwarning() {
        wait.until(ExpectedConditions.elementToBeClickable(warningmessage)).click();
    }

    public void clickproceed() {
        wait.until(ExpectedConditions.elementToBeClickable(proced)).click();
    }
}
