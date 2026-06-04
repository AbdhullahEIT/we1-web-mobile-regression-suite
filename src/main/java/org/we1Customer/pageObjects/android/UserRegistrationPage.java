package org.we1Customer.pageObjects.android;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.we1Customer.utils.AndroidActions;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;

public class UserRegistrationPage extends AndroidActions {

    // driver is inherited from AndroidActions

    public UserRegistrationPage(AndroidDriver driver) {
        super(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    // ---------- ELEMENTS ----------

    // The input fields do not have unique accessibility IDs, so we identify them by
    // index. Phone is pre-filled (not an EditText).
    // 0: Name, 1: Email, 2: Referral Code

    @AndroidFindBy(accessibility = "Sign Up")
    private WebElement registerButton;

    @AndroidFindBy(accessibility = "Login")
    private WebElement loginLink;

    @AndroidFindBy(accessibility = "Male")
    private WebElement maleOption;

    @AndroidFindBy(accessibility = "Female")
    private WebElement femaleOption;

    // Terms checkbox - using xpath to find the clickable checkbox area
    @AndroidFindBy(xpath = "//android.widget.CheckBox | //android.view.View[@checkable='true'] | //android.view.View[contains(@content-desc,'Terms')]")
    private WebElement termsCheckBox;

    // Driver app: CheckBox with content-desc="Get started with" (confirmed via
    // Appium Inspector)
    // Customer app: ImageView with content-desc="Get started with"
    @AndroidFindBy(xpath = "//*[contains(@content-desc, 'Get started with')]")
    private WebElement getStartedTitle;

    @AndroidFindBy(accessibility = "Skip")
    private WebElement skipButton;

    @AndroidFindBy(accessibility = "Get Started")
    private WebElement getStartedButton;

    // ---------- ACTIONS ----------

    public void handleWelcomeScreen() {
        try {
            if (driver.findElements(AppiumBy.accessibilityId("Skip")).size() > 0) {
                skipButton.click();
            } else if (driver.findElements(AppiumBy.accessibilityId("Get Started")).size() > 0) {
                getStartedButton.click();
            }
        } catch (Exception e) {
            System.out.println("DEBUG: Handled exception in welcome screen lookup: " + e.getMessage());
        }
    }

    public void verifyGetStartedScreen() {
        String text = getStartedTitle.getAttribute("content-desc");
        if (!text.contains("Get started with")) {
            throw new RuntimeException("Get Started screen not displayed. Found: " + text);
        }
    }

    public boolean isGetStartedScreenDisplayed() {
        try {
            // The "Get started with" text might not be present or might have changed.
            // A safer way to check if we are on the Registration screen is to look for the "Sign Up" button.
            System.out.println("[PC A] Verifying if Registration screen is displayed...");
            org.openqa.selenium.support.ui.WebDriverWait shortWait = new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(15));
            shortWait.until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(AppiumBy.accessibilityId("Sign Up")));
            System.out.println("[PC A] Registration screen detected successfully!");
            return true;
        } catch (Exception e) {
            System.out.println("[PC A] Registration screen not detected. Assuming existing user OTP flow.");
            return false;
        }
    }

    private WebElement getFieldByIndexWithWait(int index) {
        try {
            wait.until(org.openqa.selenium.support.ui.ExpectedConditions
                    .presenceOfAllElementsLocatedBy(AppiumBy.className("android.widget.EditText")));
            Thread.sleep(1500); // Give form layout time to settle
        } catch (Exception e) {
        }

        java.util.List<WebElement> fields = driver.findElements(AppiumBy.className("android.widget.EditText"));
        if (fields.size() > index) {
            return fields.get(index);
        } else {
            throw new RuntimeException(
                    "Could not find EditText at index " + index + ". Found only " + fields.size() + " fields.");
        }
    }

    public void enterName(String name) {
        WebElement field = getFieldByIndexWithWait(0);
        field.click();
        field.clear();
        field.sendKeys(name);
        driver.hideKeyboard();
    }

    public void enterPhoneNumber(String phone) {
        WebElement field = getFieldByIndexWithWait(1);
        field.click();
        field.clear();
        field.sendKeys(phone);
        driver.hideKeyboard();
    }

    public void enterEmail(String email) {
        // Index 1 is Email (Phone is pre-filled, not an EditText)
        WebElement field = getFieldByIndexWithWait(1);
        field.click();
        field.clear();
        field.sendKeys(email);
        driver.hideKeyboard();
    }

    public void enterReferralCode(String referralCode) {
        // Index 2 is Referral Code (Phone is pre-filled, not an EditText)
        WebElement field = getFieldByIndexWithWait(2);
        field.click();
        field.clear();
        field.sendKeys(referralCode);
        driver.hideKeyboard();
    }

    public void selectGender(String gender) {
        // scrollToText(gender); // Removing scroll as it may cause stability issues and
        // element is visible
        if (gender.equalsIgnoreCase("male")) {
            wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(maleOption)).click();
        } else {
            wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(femaleOption)).click();
        }
    }

    public void selectTermsCondition() {
        System.out.println("DEBUG: Selecting Terms & Conditions checkbox...");

        // Confirmed from Appium Inspector: element is android.widget.CheckBox
        // checkable=true, checked=false, xpath=//android.widget.CheckBox

        // PRIMARY: Wait for CheckBox and click it directly
        try {
            WebElement checkbox = wait.until(
                    org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(
                            AppiumBy.className("android.widget.CheckBox")));
            checkbox.click();
            System.out.println("DEBUG: Terms checkbox clicked via android.widget.CheckBox. SUCCESS.");
            return;
        } catch (Exception e) {
            System.out.println("DEBUG: Primary strategy failed: " + e.getMessage());
        }
        
        // Fallback: Coordinate tap
        try {
            System.out.println("DEBUG: Trying fallback coordinate tap (134, 1608)...");
            tapByCoordinates(134, 1608);
            System.out.println("DEBUG: Terms checkbox clicked via coordinate tap.");
        } catch (Exception e) {
            System.out.println("ERROR: Could not click Terms checkbox.");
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
            wait.until(org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable(registerButton)).click();
            System.out.println("SUCCESS: Sign Up button clicked via Accessibility ID.");
        } catch (Exception primaryEx) {
            System.out.println("DEBUG: Accessibility ID 'Sign Up' failed, trying fallback XPaths.");
            try {
                driver.findElement(AppiumBy.xpath(
                        "//*[@content-desc='Sign Up' or @text='Sign Up' or contains(@content-desc, 'Register')]"))
                        .click();
                System.out.println("SUCCESS: Sign Up button clicked via XPath fallback.");
            } catch (Exception xpathEx) {
                try {
                    java.util.List<WebElement> buttons = driver.findElements(AppiumBy.className("android.widget.Button"));
                    if (!buttons.isEmpty()) {
                        buttons.get(buttons.size() - 1).click();
                        System.out.println("SUCCESS: Clicked last Button element on the page.");
                    } else {
                        System.out.println("ERROR: Cannot find Sign Up button, no fallbacks succeeded.");
                    }
                } catch (Exception e) {
                    System.out.println("ERROR: Exception while finding button: " + e.getMessage());
                }
            }
        }
    }

    public void clickLoginLink() {
        loginLink.click();
    }
}
