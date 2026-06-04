package org.we1Customer.pageObjects.web;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.interactions.Actions;

public class WebAdminPage {

    private WebDriver driver;
    private WebDriverWait wait;

    // Actual Web Application DOM Locators
    private By usernameField = By.cssSelector("input[placeholder='Enter your email']");
    private By passwordField = By.cssSelector("input[placeholder='Enter your password']");
    private By loginBtn = By.cssSelector("button.we1-signin-button");

    private By driversMenu = By.xpath(
            "//h2[normalize-space()='Drivers']/ancestor::div[contains(@class, 'cursor-pointer')][1] | //h2[normalize-space()='Drivers'] | //div[normalize-space()='Drivers']");
    //private By customersMenu = By.xpath(
        //    "//h2[normalize-space()='Customers']/ancestor::div[contains(@class, 'cursor-pointer')][1] | //div[.//h2[normalize-space()='Customers']]");
    private By addDriverMenu = By
            .xpath("//div[contains(text(), 'Add Driver')] | //div[normalize-space()='Add Driver']");
    private By pendingDocumentsMenu = By.xpath(
            "//span[normalize-space()='Pending Documents']/ancestor::*[contains(@class, 'cursor-pointer')][1] | //span[normalize-space()='Pending Documents']/ancestor::a[1] | //span[normalize-space()='Pending Documents']");

    private By driverNameField = By.xpath("//label[contains(., 'Driver Full Name')]/following::input[1]");
    private By emailField = By.xpath("//label[contains(., 'Email')]/following::input[1]");
    private By driverPhoneField = By.xpath("//label[contains(., 'Contact No')]/following::input[1]");
    private By whatsappPhoneField = By.xpath("//label[contains(., 'WhatsApp Number')]/following::input[1]");
    private By sourceDropdown = By.xpath(
            "//label[contains(., 'Source')]/following::div[contains(@class, 'p-dropdown')][1] | //span[normalize-space()='Select Source']/ancestor::div[contains(@class, 'p-dropdown')]");
    private By instagramSourceOption = By.xpath(
            "//li[contains(@aria-label, 'From Instagram')] | //span[normalize-space()='From Instagram'] | //li[contains(., 'From Instagram')]");

    private By serviceCategoryDropdown = By
            .xpath("//span[contains(text(), 'Select Service category') or @aria-label='Select Service category']");
    private By autoRideOption = By.xpath("//li[contains(@aria-label, 'Auto Ride')] | //span[text()='Auto Ride']");
    private By autoRideServiceCheckbox = By.xpath(
            "//*[@id='mat-mdc-checkbox-2-input'] | //*[normalize-space()='Driver Services']/following::*[normalize-space()='Auto Ride'][1]/preceding::*[@role='checkbox' or self::input[@type='checkbox'] or contains(@class, 'checkbox')][1]");

    // Using the submit button based on text
    private By submitDriverBtn = By.xpath(
            "//button[normalize-space(text())='Submit'] | //button[contains(., 'Submit')] | //button[@type='submit']");

    public WebAdminPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void loginToAdminPortal(String username, String password) {
        System.out.println("Logging into Web Admin Portal...");
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField)).sendKeys(username);
        driver.findElement(passwordField).sendKeys(password);
        driver.findElement(loginBtn).click();
        try {
            Thread.sleep(3000);
        } catch (Exception e) {
        }
    }

    public String createNewDriver(String driverName, String driverPhone, String email) {
        System.out.println(
                "Creating new driver via Web Portal: " + driverName + ", Email: " + email + ", Phone: " + driverPhone);

        // Wait for the loading spinner to disappear before interacting with the menu
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.className("ngx-spinner-overlay")));
            Thread.sleep(1000); // Buffer to allow the fade animation to fully complete
        } catch (Exception e) {
            // If spinner isn't there, proceed
        }

        // Navigate to add driver section (Expand 'Drivers' menu then click 'Add Driver')
        WebElement driversMenuElem = wait.until(ExpectedConditions.presenceOfElementLocated(driversMenu));
        try {
            wait.until(ExpectedConditions.elementToBeClickable(driversMenuElem)).click();
        } catch (Exception e) {
            System.out.println("Standard click on Drivers menu failed, using JS fallback.");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", driversMenuElem);
        }
        WebElement addDriverElem = wait.until(ExpectedConditions.presenceOfElementLocated(addDriverMenu));
        try {
            wait.until(ExpectedConditions.elementToBeClickable(addDriverElem)).click();
        } catch (Exception e) {
            System.out.println("Standard click on Add Driver failed, using JS fallback.");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addDriverElem);
        }

        // Select Service Category first
        wait.until(ExpectedConditions.elementToBeClickable(serviceCategoryDropdown)).click();
        wait.until(ExpectedConditions.elementToBeClickable(autoRideOption)).click();

        // Fill driver details
        wait.until(ExpectedConditions.visibilityOfElementLocated(driverNameField)).sendKeys(driverName);
        driver.findElement(emailField).sendKeys(email);
        driver.findElement(driverPhoneField).sendKeys(driverPhone);

        // If "Is WhatsApp Number" is already selected, the separate WhatsApp field is hidden.
        // Leave the checkbox as-is and only fill WhatsApp Number when the field is visible.
        try {
            java.util.List<WebElement> whatsappFields = driver.findElements(whatsappPhoneField);
            if (!whatsappFields.isEmpty() && whatsappFields.get(0).isDisplayed()) {
                whatsappFields.get(0).sendKeys(driverPhone);
            }
        } catch (Exception e) {
            System.out.println("WhatsApp number field not visible; leaving Is WhatsApp Number checkbox as-is.");
        }

        // Enter third contact number (Emergency Contact)
        try {
            String emergencyContact = "75" + (long) (Math.random() * 100000000L);
            WebElement contact3 = driver.findElement(By.xpath("(//input[@placeholder='Type here'])[3]"));
            contact3.sendKeys(emergencyContact);
        } catch (Exception e) {
            System.out.println("Could not enter 3rd contact number");
        }

        // Upload Image
        try {
            String imagePath = "C:\\Users\\EIT\\Downloads\\profile_img.jpg";
            WebElement fileInput = driver.findElement(By.xpath("//input[@type='file']"));
            fileInput.sendKeys(imagePath);
            Thread.sleep(1000); // give it a moment to attach
        } catch (Exception e) {
            System.out.println("Could not upload image: " + e.getMessage());
        }

        // Select Source
        try {
            WebElement sourceDropdownElem = wait.until(ExpectedConditions.presenceOfElementLocated(sourceDropdown));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});",
                    sourceDropdownElem);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", sourceDropdownElem);
            WebElement instagramOption = wait.until(ExpectedConditions.elementToBeClickable(instagramSourceOption));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", instagramOption);
        } catch (Exception e) {
            System.out.println("Could not select Source as From Instagram: " + e.getMessage());
        }

        // Select Vehicle Type
        try {
            // Find the specific Vehicle Type dropdown trigger using its label
            WebElement vehicleDropdown = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                    "//label[contains(., 'Vehicle Type')]/following::div[contains(@class, 'p-dropdown')][1] | //span[contains(@aria-label, 'select vehicle type') or contains(text(), 'select vehicle type')]/ancestor::div[contains(@class, 'p-dropdown')] | //span[contains(@aria-label, 'select vehicle type')]")));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", vehicleDropdown);

            // Wait a moment for the dropdown animation
            Thread.sleep(500);

            // Find and click the 'Pink Auto' option
            WebElement autoTestOpt = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(
                    "//li[contains(@aria-label, 'Pink Auto')] | //span[text()='Pink Auto'] | //li[contains(., 'Pink Auto')]")));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", autoTestOpt);
        } catch (Exception e) {
            System.out.println("Could not select Vehicle type: " + e.getMessage());
        }

        // Enter Model Year
        try {
            WebElement modelYear = driver.findElement(By.xpath(
                    "(//input[@placeholder='Type here'])[4] | //label[contains(., 'Model')]/following::input[1]"));
            modelYear.sendKeys("2015");
        } catch (Exception e) {
            System.out.println("Could not enter model year");
        }

        // Fill Vehicle Details
        try {
            String randomPlateNo = "TN" + (int) (Math.random() * 90 + 10) + "C" + (int) (Math.random() * 9000 + 1000);
            driver.findElement(By.xpath("//label[contains(., 'Plate No')]/following::input[1]"))
                    .sendKeys(randomPlateNo);
            driver.findElement(By.xpath("//label[contains(., 'Model Name')]/following::input[1]")).sendKeys("Apex");

            // Upload Vehicle Image
            String vehicleImagePath = "C:\\Users\\EIT\\Downloads\\vehicle_img.jpg";
            try {
                WebElement vehicleFileInput = driver.findElements(By.xpath("//input[@type='file']")).get(1);
                vehicleFileInput.sendKeys(vehicleImagePath);
                Thread.sleep(1000);
            } catch (Exception fileEx) {
                System.out.println("Could not upload vehicle image (2nd file input). Trying fallback.");
                driver.findElement(By.xpath("(//input[@type='file'])[last()]")).sendKeys(vehicleImagePath);
                Thread.sleep(1000);
            }
        } catch (Exception e) {
            System.out.println("Could not fill vehicle details: " + e.getMessage());
        }

        // Fill Bank Details
        try {
            driver.findElement(By.xpath("//label[contains(., 'Bank Name')]/following::input[1]")).sendKeys("HDFC");
            driver.findElement(By.xpath("//label[contains(., 'Bank Location')]/following::input[1]"))
                    .sendKeys("chennai");
            String randomAccountNo = "546" + (long) (Math.random() * 10000000000L);
            driver.findElement(By.xpath("//label[contains(., 'Account Number')]/following::input[1]"))
                    .sendKeys(randomAccountNo);
            driver.findElement(By.xpath("//label[contains(., 'Account Holder Name')]/following::input[1]"))
                    .sendKeys(driverName);
            driver.findElement(By.xpath("//label[contains(., 'Payment Email Address')]/following::input[1]"))
                    .sendKeys(email);
            driver.findElement(By.xpath("//label[contains(., 'IFSC Code')]/following::input[1]"))
                    .sendKeys("HDFC0001284");
            selectAutoRideService();
        } catch (Exception e) {
            System.out.println("Could not fill bank details: " + e.getMessage());
        }

        driver.findElement(submitDriverBtn).click();

        // Adding a short wait so the backend registers the driver before Appium tries
        // to login
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
        }

        // Return the phone number to be used in Mobile apps
        return driverPhone;
    }

    private void selectAutoRideService() {
        try {
            WebElement autoRideCheckbox = wait.until(ExpectedConditions.presenceOfElementLocated(autoRideServiceCheckbox));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});",
                    autoRideCheckbox);
            if (!isCheckboxSelected(autoRideCheckbox)) {
                clickCheckbox(autoRideCheckbox);
            }
        } catch (Exception e) {
            System.out.println("Could not select Auto Ride driver service checkbox: " + e.getMessage());
        }
    }

    private boolean isCheckboxSelected(WebElement checkbox) {
        try {
            if (checkbox.isSelected()) {
                return true;
            }
        } catch (Exception ignored) {
        }

        String checked = checkbox.getAttribute("checked");
        String ariaChecked = checkbox.getAttribute("aria-checked");
        String className = checkbox.getAttribute("class");
        return "true".equalsIgnoreCase(checked)
                || "true".equalsIgnoreCase(ariaChecked)
                || (className != null && className.contains("checked"));
    }

    private void clickCheckbox(WebElement checkbox) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(checkbox)).click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", checkbox);
        }
    }

    public void approvePendingDocument(String driverPhone) {
        System.out.println("Approving pending documents for driver: " + driverPhone);

        openPendingDocuments();

        // Wait for spinner
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.className("ngx-spinner-overlay")));
            Thread.sleep(1000);
        } catch (Exception e) {
        }

        // Click contact field filter and enter phone
        System.out.println("Entering phone number in contact filter...");
        By contactFilter = By.xpath("(//input[contains(@class,'ag-input-field-input')])[8]");
        WebElement filter = wait.until(ExpectedConditions.elementToBeClickable(contactFilter));
        filter.click();
        filter.clear();
        filter.sendKeys(driverPhone);

        // Wait for grid to filter
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
        }

        // Scroll the AG Grid horizontally to the right so that the Action column
        // renders
        System.out.println("Scrolling AG Grid horizontally...");
        try {
            ((JavascriptExecutor) driver)
                    .executeScript("document.querySelector('.ag-body-horizontal-scroll-viewport').scrollLeft = 2000;");
            Thread.sleep(1000); // Give AG Grid time to render the new columns into the DOM
        } catch (Exception e) {
            System.out.println("Could not scroll grid: " + e.getMessage());
        }

        // Click navigate icon using JS (to handle horizontal scrolling automatically)
        System.out.println("Clicking Navigate icon...");
        By navigateIcon = By.xpath("//i[@class='bi bi-file-earmark-text cursor-pointer gridIcon Navigate']");
        WebElement navElem = wait.until(ExpectedConditions.presenceOfElementLocated(navigateIcon));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'center'});",
                navElem);
        try {
            Thread.sleep(500);
        } catch (Exception e) {
        }
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", navElem);

        // Wait for spinner
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.className("ngx-spinner-overlay")));
            Thread.sleep(2000);
        } catch (Exception e) {
        }

        // Click thumbs up to approve using JS
        System.out.println("Clicking thumbs up icon to approve...");
        By thumbsUp = By.xpath("//i[contains(@class,'bi-hand-thumbs-up-fill')]");
        WebElement thumbsUpElem = wait.until(ExpectedConditions.presenceOfElementLocated(thumbsUp));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'center'});",
                thumbsUpElem);
        try {
            Thread.sleep(500);
        } catch (Exception e) {
        }
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", thumbsUpElem);

        // Wait for spinner or success
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
        }
        System.out.println("Document approved successfully on Super Admin Web.");
    }

    public void openPendingDocuments() {
        System.out.println("Opening Pending Documents on Super Admin Web...");

        // Wait for spinner to disappear
        try {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.className("ngx-spinner-overlay")));
            Thread.sleep(1000);
        } catch (Exception e) {
        }

        // Reset the left menu state by clicking Customers first, then open Drivers.
        WebElement customersMenuElem = wait.until(ExpectedConditions.presenceOfElementLocated(customersMenu));
        new Actions(driver).moveToElement(customersMenuElem).pause(Duration.ofMillis(500)).perform();
        clickElement(customersMenuElem, "Customers menu");

        WebElement driversMenuElem = wait.until(ExpectedConditions.presenceOfElementLocated(driversMenu));
        new Actions(driver).moveToElement(driversMenuElem).pause(Duration.ofMillis(500)).perform();
        clickElement(driversMenuElem, "Drivers menu");

        WebElement pendingMenu = wait.until(ExpectedConditions.presenceOfElementLocated(pendingDocumentsMenu));
        new Actions(driver).moveToElement(pendingMenu).pause(Duration.ofMillis(500)).perform();
        clickElement(pendingMenu, "Pending Documents");
    }

    private void clickElement(WebElement element, String name) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element)).click();
        } catch (Exception e) {
            System.out.println("Standard click on " + name + " failed, using JS fallback.");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }
}
