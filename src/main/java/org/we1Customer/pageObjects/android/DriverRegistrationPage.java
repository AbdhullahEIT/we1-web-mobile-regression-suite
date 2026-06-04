package org.we1Customer.pageObjects.android;

import java.util.List;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.we1Customer.utils.AndroidActions;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import java.time.Duration;
import java.util.Arrays;

/**
 * Page Object for Driver Registration Form.
 *
 * Driver registration flow field mapping (by EditText index):
 * Index 0 → Full Name
 * Index 1 → Email
 * Phone number is pre-filled and not an EditText.
 *
 * Additional elements:
 * - Gender: Male / Female (accessibility ID)
 * - Terms & Conditions: CheckBox
 * - Sign Up button
 * - Login link
 */
public class DriverRegistrationPage extends AndroidActions {

    // driver is inherited from AndroidActions

    public DriverRegistrationPage(AndroidDriver driver) {
        super(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    // ---------- ELEMENTS ----------

    @AndroidFindBy(accessibility = "Sign Up")
    private WebElement registerButton;

    @AndroidFindBy(accessibility = "Login")
    private WebElement loginLink;

    @AndroidFindBy(accessibility = "Male")
    private WebElement maleOption;

    @AndroidFindBy(accessibility = "Female")
    private WebElement femaleOption;

    // Terms checkbox — stable locator
    @AndroidFindBy(accessibility = "Get started with")
    private WebElement termsCheckBox;

    // Driver app: CheckBox with content-desc="Get started with"
    @AndroidFindBy(xpath = "//*[contains(@content-desc, 'Get started with')]")
    private WebElement getStartedTitle;

    @AndroidFindBy(xpath = "//*[@text='Skip' or @content-desc='Skip']")
    private WebElement skipButton;

    @AndroidFindBy(xpath = "//*[@text='Get Started' or @content-desc='Get Started']")
    private WebElement getStartedButton;

    // ---------- ACTIONS ----------

    public void handleWelcomeScreen() {
        if (driver.findElements(AppiumBy.xpath("//*[@text='Skip' or @content-desc='Skip']")).size() > 0) {
            skipButton.click();
        } else if (driver.findElements(AppiumBy.xpath("//*[@text='Get Started' or @content-desc='Get Started']"))
                .size() > 0) {
            getStartedButton.click();
        }
    }

    /**
     * Verify that the "Get started with" registration screen is displayed.
     */
    public void verifyGetStartedScreen() {
        String text = getStartedTitle.getAttribute("content-desc");
        if (!text.contains("Get started with")) {
            throw new RuntimeException("Get Started screen not displayed. Found: " + text);
        }
    }

    /**
     * Check whether the "Get started with" screen is currently displayed.
     */
    public boolean isGetStartedScreenDisplayed() {
        try {
            return getStartedTitle.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // ---------- FIELD INPUT METHODS ----------
    // Same pattern as UserRegistrationPage (proven to work in LoginTest)

    public void enterName(String name) {
        System.out.println("DEBUG: Entering name: " + name);
        try {
            // Find all EditTexts and pick the first one (Name)
            java.util.List<WebElement> fields = wait.until(org.openqa.selenium.support.ui.ExpectedConditions
                    .presenceOfAllElementsLocatedBy(AppiumBy.className("android.widget.EditText")));
            WebElement field = fields.get(0);
            field.click();
            field.clear();
            field.sendKeys(name);
            System.out.println("SUCCESS: Name entered.");
            try {
                driver.hideKeyboard();
                Thread.sleep(500);
            } catch (Exception ignore) {
            }
        } catch (Exception e) {
            System.out.println("ERROR: Name entry failed: " + e.getMessage());
        }
    }

    public void enterPhoneNumber(String phone) {
        System.out.println("DEBUG: Entering phone via ADB: " + phone);
        try {
            java.util.List<WebElement> fields = driver.findElements(AppiumBy.className("android.widget.EditText"));
            if (fields.size() > 1) {
                WebElement field = fields.get(1);
                field.click();
            }
            Thread.sleep(300);
            String udid = (String) driver.getCapabilities().getCapability("udid");
            if (udid == null)
                udid = "emulator-5554";
            Runtime.getRuntime().exec("adb -s " + udid + " shell input text " + phone);
            driver.hideKeyboard();
        } catch (Exception e) {
            System.out.println("ERROR: Phone entry failed.");
        }
    }

    public void enterEmail(String email) {
        System.out.println("DEBUG: Entering email: " + email);
        try {
            // Wait for EditText presence again
            java.util.List<WebElement> fields = wait.until(org.openqa.selenium.support.ui.ExpectedConditions
                    .presenceOfAllElementsLocatedBy(AppiumBy.className("android.widget.EditText")));
            WebElement field = null;
            if (fields.size() > 1) {
                field = fields.get(1); // Standard layout: Name is 0, Email is 1
            } else if (fields.size() > 0) {
                field = fields.get(fields.size() - 1);
            } else {
                throw new Exception("No EditText fields found for email.");
            }

            field.click();
            Thread.sleep(500);
            field.clear();
            field.sendKeys(email);
            System.out.println("SUCCESS: Email entered: " + email);
            try {
                driver.hideKeyboard();
                Thread.sleep(500);
            } catch (Exception ignore) {
            }
        } catch (Exception e) {
            System.out.println("ERROR: Email entry failed: " + e.getMessage());
        }
    }

    public void enterReferralCode(String referralCode) {
        System.out.println("DEBUG: Entering referral code: " + referralCode);
        WebElement field = null;
        try {
            field = driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiSelector().className(\"android.widget.EditText\").textContains(\"Referral\")"));
        } catch (Exception e) {
            try {
                field = driver.findElement(AppiumBy.androidUIAutomator(
                        "new UiSelector().className(\"android.widget.EditText\").descriptionContains(\"Referral\")"));
            } catch (Exception e2) {
                List<WebElement> fields = driver.findElements(AppiumBy.className("android.widget.EditText"));
                if (fields.size() >= 3) {
                    field = fields.get(fields.size() - 1);
                }
            }
        }

        if (field != null) {
            field.click();
            field.clear();
            field.sendKeys(referralCode);
            System.out.println("SUCCESS: Referral code entered.");
        }
    }

    /**
     * Select the driver's gender — Male or Female.
     */
    public void selectGender(String gender) {
        System.out.println("DEBUG: Selecting gender: " + gender);
        try {
            if (gender.equalsIgnoreCase("male")) {
                // Primary: Accessibility ID
                try {
                    wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(maleOption))
                            .click();
                } catch (Exception e1) {
                    // Fallback 1: XPath
                    driver.findElement(AppiumBy.xpath("//*[@content-desc='Male' or @text='Male']")).click();
                }
            } else {
                try {
                    wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(femaleOption))
                            .click();
                } catch (Exception e1) {
                    // Fallback 1: XPath
                    driver.findElement(AppiumBy.xpath("//*[@content-desc='Female' or @text='Female']")).click();
                }
            }
            System.out.println("SUCCESS: Gender selected.");
            Thread.sleep(500);
        } catch (Exception e) {
            System.out.println("ERROR: Could not select gender: " + e.getMessage());
        }
    }

    /**
     * Select the Terms & Conditions checkbox.
     * Uses UIAutomator to scroll T&C into view and click the checkbox directly.
     */

    public void selectTermsCondition() {
        System.out.println("DEBUG: Clicking Terms & Conditions checkbox using coordinates...");

        try {
            // Hide keyboard if present
            try {
                driver.hideKeyboard();
                Thread.sleep(500);
            } catch (Exception ignored) {
            }

            // Tap using given coordinates
            tapByCoordinates(134, 1608);

            Thread.sleep(1000);
            System.out.println("✅ Checkbox clicked at (134,1608)");

        } catch (Exception e) {
            System.out.println("❌ Coordinate tap failed: " + e.getMessage());
        }
    }

    public void clickRegister() {
        System.out.println("DEBUG: Attempting to click Sign Up button.");
        try {
            driver.hideKeyboard();
            Thread.sleep(500);
        } catch (Exception e) {
        }

        try {
            System.out.println("DEBUG: Waiting for the Sign Up button to be clickable.");
            try {
                wait.until(ExpectedConditions.elementToBeClickable(registerButton)).click();
                System.out.println("SUCCESS: Sign Up button clicked via Accessibility ID.");
            } catch (Exception primaryEx) {
                System.out.println("DEBUG: Accessibility ID 'Sign Up' failed, trying fallback XPaths.");
                try {
                    // Very common fallback for sign-up/register buttons
                    driver.findElement(AppiumBy.xpath(
                            "//*[@content-desc='Sign Up' or @text='Sign Up' or contains(@content-desc, 'Register')]"))
                            .click();
                    System.out.println("SUCCESS: Sign Up button clicked via XPath fallback.");
                } catch (Exception xpathEx) {
                    // Try finding the last Button or ViewGroup on the page
                    List<WebElement> buttons = driver.findElements(AppiumBy.className("android.widget.Button"));
                    if (!buttons.isEmpty()) {
                        buttons.get(buttons.size() - 1).click();
                        System.out.println("SUCCESS: Clicked last Button element on the page.");
                    } else {
                        throw new RuntimeException("Cannot find Sign Up button, no fallbacks succeeded.");
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to click Sign Up button entirely.");
            throw new RuntimeException("Cannot find Sign Up button", e);
        }
    }

    /**
     * Click the Login link to navigate to the login screen.
     */
    public void clickLoginLink() {
        loginLink.click();
    }

    // ---------- BANK DETAILS ----------
    public void fillBankDetails(String ifsc, String accNo, String bankName, String location, String accHolder,
            String email) {
        System.out.println("DEBUG: Waiting for Bank Details page...");
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Bank Details")));
            System.out.println("DEBUG: Bank Details page displayed.");

            String[] inputValues = {ifsc, accNo, bankName, location, accHolder, email};
            String[] fieldNames = {"IFSC", "Account Number", "Bank Name", "Bank Location", "Account Holder Name", "Payment Email"};

            for (int i = 0; i < inputValues.length; i++) {
                try {
                    System.out.println("DEBUG: Entering " + fieldNames[i] + "...");
                    
                    // Wait for the specific field instance to be present
                    WebElement field = wait.until(ExpectedConditions.presenceOfElementLocated(
                            AppiumBy.androidUIAutomator("new UiSelector().className(\"android.widget.EditText\").instance(" + i + ")")));
                    
                    field.click();
                    Thread.sleep(500); // Wait for keyboard to fully pop up
                    field.clear();
                    field.sendKeys(inputValues[i]);
                    System.out.println("SUCCESS: " + fieldNames[i] + " entered.");
                } catch (Exception e) {
                    System.out.println("WARNING: Could not find " + fieldNames[i] + " at instance " + i + ". Maybe off-screen.");
                    // Fallback using general EditText array
                    try {
                        List<WebElement> fields = driver.findElements(AppiumBy.className("android.widget.EditText"));
                        if (fields.size() > 0) {
                            WebElement field = fields.get(fields.size() - 1);
                            field.click();
                            Thread.sleep(500);
                            field.clear();
                            field.sendKeys(inputValues[i]);
                        }
                    } catch (Exception innerException) {
                        System.out.println("ERROR: Fallback failed for " + fieldNames[i] + " - " + innerException.getMessage());
                    }
                }
                
                try {
                    driver.hideKeyboard();
                    Thread.sleep(500); // Wait for keyboard to fully hide
                } catch (Exception ignored) {
                }
            }

            // Click Next
            try {
                WebElement nextBtn = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.accessibilityId("Next")));
                nextBtn.click();
                System.out.println("DEBUG: Bank details submitted. Clicked Next.");
            } catch (Exception e) {
                System.out.println("WARNING: Next button not found immediately. Trying generic fallback...");
                driver.findElement(AppiumBy.xpath("//*[contains(@content-desc, 'Next') or contains(@text, 'Next')]")).click();
                System.out.println("DEBUG: Clicked Next using XPath fallback.");
            }
            Thread.sleep(2000);

        } catch (Exception e) {
            System.out.println("ERROR: Failed during Bank Details fill: " + e.getMessage());
        }
    }

    public boolean isBankDetailsDisplayed() {
        try {
            return !driver.findElements(AppiumBy.accessibilityId("Bank Details")).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }
}
