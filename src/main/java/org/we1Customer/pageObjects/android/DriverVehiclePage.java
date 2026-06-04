package org.we1Customer.pageObjects.android;

import java.util.List;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.we1Customer.utils.AndroidActions;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;

/**
 * Page Object for Driver Registration - Service & Vehicle Selection and Vehicle
 * Details.
 * 
 * Flow:
 * 1. Select Service & Vehicle page: Select Auto → Check Auto Ride → Next
 * 2. Vehicle Details page: Upload image, vehicle type, manufacturer, model,
 * year, plate, seats, color → Save
 */
public class DriverVehiclePage extends AndroidActions {

    // driver is inherited from AndroidActions

    public DriverVehiclePage(AndroidDriver driver) {
        super(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    // ==================== SELECT SERVICE & VEHICLE PAGE ====================

    public void selectAutoService() {
        System.out.println("DEBUG: Selecting Auto service...");
        try {
            // Using the UI index/class pattern found in the screenshot
            WebElement autoOption = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//android.widget.ImageView[@content-desc='Auto']")));
            autoOption.click();
            System.out.println("Selected 'Auto' service.");
        } catch (Exception e) {
            System.out.println("DEBUG: 'Auto' xpath not found, trying exact accessibilityId...");
            try {
                WebElement autoOption = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.accessibilityId("Auto")));
                autoOption.click();
                System.out.println("Selected 'Auto' service via accessibilityId.");
            } catch (Exception ex) {
                System.out.println("DEBUG: Could not find Auto service option.");
                ex.printStackTrace();
            }
        }
    }

    public void selectAutoRideCheckbox() {
        System.out.println("DEBUG: Selecting Auto Ride checkbox...");
        try {
            // Locating the first checkbox using class name
            WebElement checkbox = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.className("android.widget.CheckBox")));
            checkbox.click();
            System.out.println("Selected 'Auto Ride' checkbox via class name.");
        } catch (Exception e) {
            System.out.println("DEBUG: 'android.widget.CheckBox' not found, trying accessibilityId...");
            try {
                WebElement checkbox = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.accessibilityId("Auto Ride")));
                checkbox.click();
                System.out.println("Selected 'Auto Ride' checkbox via accessibilityId.");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Click the Next button to proceed to Vehicle Details.
     */
    public void clickNext() {
        System.out.println("DEBUG: Clicking Next button...");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId("Next"))).click();
            System.out.println("Clicked Next button via accessibilityId.");
        } catch (Exception e) {
            System.out.println("DEBUG: Could not click Next via accessibilityId, trying xpath fallback...");
            try {
                wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[@content-desc='Next' or @text='Next']"))).click();
                System.out.println("Clicked Next button via xpath.");
            } catch (Exception ex) {
                System.out.println("ERROR: Could not click Next button.");
                throw ex;
            }
        }
    }

    // ==================== VEHICLE DETAILS PAGE ====================

    /**
     * Upload vehicle image by pushing it to the emulator and selecting it.
     * Uses ADB to push the image file, then clicks the upload area and selects the
     * image.
     */
    public void uploadVehicleImage(String localImagePath) {
        System.out.println("DEBUG: Uploading vehicle image from: " + localImagePath);
        try {
            // Step 1: Push image to emulator's Downloads folder via Appium (OPTIONAL)
            try {
                System.out.println("DEBUG: Pushing file to emulator via Appium...");
                driver.pushFile("/sdcard/Download/vehicle_image.jpg", new java.io.File(localImagePath));
                Thread.sleep(2000);

                // Step 2: Refresh media store
                try {
                    driver.executeScript("mobile: shell", java.util.Map.of(
                        "command", "am",
                        "args", java.util.List.of("broadcast", "-a", "android.intent.action.MEDIA_SCANNER_SCAN_FILE", "-d", "file:///sdcard/Download/vehicle_image.jpg")
                    ));
                } catch (Exception e) {
                    System.out.println("DEBUG: Media scanner broadcast skipped (requires relaxed security).");
                }
                Thread.sleep(2000);
            } catch (Exception pushEx) {
                System.out.println("DEBUG: Could not push vehicle image to emulator (File not found locally). Assuming image is already on the emulator!");
            }

            // Step 3: Click the upload area
            try {
                WebElement uploadArea = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath(
                                "//*[@content-desc='Upload Vehicle Image' or contains(@content-desc, 'Upload')] | //android.widget.ImageView[1]")));
                uploadArea.click();
            } catch (Exception e) {
                System.out.println("DEBUG: Could not find 'Upload Vehicle Image'. Trying fallback...");
                tapAtCoordinates(540, 400); // Center-top fallback
            }
            Thread.sleep(2000);

            // Step 4: Click the GALLERY button
            try {
                WebElement galleryBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath(
                                "//*[@content-desc='GALLERY' or @text='GALLERY' or contains(@content-desc, 'Gallery')] | //*[@content-desc='Gallery']")));
                galleryBtn.click();
            } catch (Exception e) {
                System.out.println("DEBUG: Could not click GALLERY button.");
            }
            Thread.sleep(2000);

            // Step 5: Select the image from the gallery
            try {
                System.out.println("DEBUG: Waiting for gallery images to load...");
                // Combine both Android 13+ photo picker and standard documents UI locators
                List<WebElement> images = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                        AppiumBy.xpath(
                                "//android.widget.ImageView[@resource-id='com.google.android.providers.media.module:id/icon_thumbnail'] | //*[@resource-id='com.google.android.documentsui:id/icon_thumb'] | //*[@resource-id='com.android.documentsui:id/icon_thumb']")));
                if (images.size() > 0) {
                    images.get(0).click();
                    System.out.println("Selected vehicle image from gallery via WebElement.");
                } else {
                    throw new Exception("Empty image list");
                }
            } catch (Exception e) {
                System.out.println("DEBUG: Could not select image via combined xpath. Trying alternate UI Automator fallback...");
                try {
                    WebElement thumb = wait.until(ExpectedConditions.elementToBeClickable(
                            AppiumBy.androidUIAutomator(
                                    "new UiSelector().resourceId(\"com.google.android.documentsui:id/icon_thumb\")")));
                    thumb.click();
                    System.out.println("Selected vehicle image via UI Automator.");
                } catch (Exception e2) {
                    System.out.println("DEBUG: Could not select image via UI Automator. Trying ADB tap fallback at (177, 752).");
                    try {
                        tapAtCoordinates(177, 752);
                        System.out.println("Selected vehicle image from gallery via ADB tap.");
                    } catch (Exception ex) {
                    }
                }
            }
            Thread.sleep(2000);

            // Step 6: Click Crop button
            try {
                System.out.println("DEBUG: Waiting for Crop button...");
                WebElement cropBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath(
                                "//android.widget.Button[@text='Crop' or @content-desc='Crop'] | //*[@resource-id='com.we1.driver:id/menu_crop'] | //*[@content-desc='Crop']")));
                cropBtn.click();
                System.out.println("Clicked Crop button via WebElement.");
            } catch (Exception e) {
                System.out.println(
                        "DEBUG: Could not click Crop button via WebElement. Trying ADB tap fallback at (950, 150) (Top right corner).");
                try {
                    tapAtCoordinates(950, 150);
                    System.out.println("Clicked Crop button via ADB tap.");
                } catch (Exception ex) {
                }
            }
            Thread.sleep(2000);

            System.out.println("Vehicle image upload completed.");

        } catch (Exception e) {
            System.out.println("DEBUG: Error uploading vehicle image: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Select vehicle type by clicking the 'Select Vehicle Type' dropdown button
     * and then choosing the desired option.
     */
    public void selectVehicleType(String type) {
        System.out.println("DEBUG: Selecting vehicle type: " + type);
        try {
            // First Attempt: Exact accessibility ID
            try {
                WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.accessibilityId("Select Vehicle Type")));
                dropdown.click();
                System.out.println("DEBUG: Clicked dropdown via exact accessibility ID.");
            } catch (Exception e1) {
                System.out.println("DEBUG: First attempt failed. Trying xpath for Vehicle Type dropdown...");
                // Second Attempt: Contains text/desc
                try {
                    WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath("//*[contains(@content-desc, 'Vehicle Type') or contains(@text, 'Vehicle Type')] | //android.widget.Button[contains(@content-desc, 'Select')]")));
                    dropdown.click();
                    System.out.println("DEBUG: Clicked dropdown via xpath fallback.");
                } catch (Exception e2) {
                    System.out.println("DEBUG: Both lookups failed. Resorting to coordinate tap (500, 750) for the dropdown.");
                    tapAtCoordinates(500, 750); // Fallback tap approximate position below image upload
                }
            }
            
            Thread.sleep(1500); // Give the popup list time to animate in
            
            // Now select the value from the list
            try {
                WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[@content-desc='" + type + "' or @text='" + type + "']")));
                option.click();
            } catch (Exception e3) {
                 System.out.println("DEBUG: Could not explicitly find precise '" + type + "' option. Trying partial search...");
                 WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[contains(@content-desc, '" + type + "') or contains(@text, '" + type + "')]")));
                 option.click();
            }
            
            System.out.println("Selected vehicle type: " + type);
            Thread.sleep(1500); // Explicit pause to confirm step
        } catch (Exception e) {
            System.out.println("DEBUG: Could not completely select vehicle type: " + type + " | Reason: " + e.getMessage());
        }
    }

    /**
     * Helper to enter text into an EditText field located by its
     * accessibilityId/hint text.
     * Uses Appium's sendKeys directly — no hardcoded coordinates.
     */
    private void enterTextInField(String accessibilityId, String text) {
        System.out.println("DEBUG: Entering '" + text + "' into field: " + accessibilityId);
        try {
            // Try by accessibility ID first
            WebElement field = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId(accessibilityId)));
            field.clear();
            field.sendKeys(text);
            System.out.println("Entered '" + text + "' into '" + accessibilityId + "'");
        } catch (Exception e) {
            try {
                // Fallback: find EditText following a label that contains the field name
                WebElement field = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//android.widget.EditText[@content-desc='" + accessibilityId + "']"
                                + " | //android.widget.EditText[@hint='" + accessibilityId + "']"
                                + " | //*[@content-desc='" + accessibilityId + "']")));
                field.clear();
                field.sendKeys(text);
                System.out.println("Entered '" + text + "' via xpath.");
            } catch (Exception ex) {
                System.out.println("DEBUG: Failed to enter field '" + accessibilityId + "': " + ex.getMessage());
            }
        }
    }

    /**
     * Enter manufacturer name - EditText instance 0 (top field, first in DOM).
     */
    public void enterManufacturer(String manufacturer) {
        System.out.println("DEBUG: Entering manufacturer: " + manufacturer);
        enterFieldByIndex(0, manufacturer);
    }

    /**
     * Enter model name - EditText instance 1 (middle field, second in DOM
     * top-to-bottom).
     */
    public void enterModel(String model) {
        System.out.println("DEBUG: Entering model: " + model);
        enterFieldByIndex(1, model);
    }

    /**
     * Select the manufacturing year via the 'Select Model Year' dropdown button.
     */
    public void selectYear(String year) {
        System.out.println("DEBUG: Selecting year: " + year);
        try {
            WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId("Select Model Year")));
            dropdown.click();
            Thread.sleep(1000);
            WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//*[@content-desc='" + year + "' or @text='" + year + "']")));
            option.click();
            System.out.println("Selected year: " + year);
            Thread.sleep(1500); // Explicit pause to confirm step
        } catch (Exception e) {
            System.out.println("DEBUG: Could not select year: " + year);
            e.printStackTrace();
        }
    }

    /**
     * Enter plate number - EditText instance 2 (bottom field, third in DOM
     * top-to-bottom).
     */
    public void enterPlateNumber(String plateNo) {
        System.out.println("DEBUG: Entering plate number: " + plateNo);
        
        // 1. First, scroll down slightly to ensure the Plate Number field isn't hidden below the screen fold.
        try {
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true)).scrollForward()"));
            Thread.sleep(1000);
        } catch (Exception ignored) {
             System.out.println("DEBUG: Scroll forward failed or not scrollable. Proceeding.");
        }

        // 2. Intelligently find the field. Since Manufacturer and Model are already filled,
        // their text won't be empty. The first empty EditText on screen should be the Plate Number.
        try {
            List<WebElement> editTexts = driver.findElements(AppiumBy.className("android.widget.EditText"));
            System.out.println("DEBUG: Found " + editTexts.size() + " EditText fields post-scroll.");
            
            boolean entered = false;
            for (int i = 0; i < editTexts.size(); i++) {
                WebElement field = editTexts.get(i);
                String text = field.getText();
                
                // If it's empty, or contains original hint text like "Plate" or "Enter"
                if (text == null || text.trim().isEmpty() || text.toLowerCase().contains("plate") || text.toLowerCase().contains("enter")) {
                    field.click();
                    field.clear();
                    field.sendKeys(plateNo);
                    System.out.println("Entered '" + plateNo + "' successfully into empty EditText index " + i);
                    entered = true;
                    break;
                }
            }
            
            if (!entered) {
                // Extreme fallback: Try updating the very last EditText found
                if (editTexts.size() > 0) {
                     WebElement lastField = editTexts.get(editTexts.size() - 1);
                     lastField.click();
                     lastField.clear();
                     lastField.sendKeys(plateNo);
                     System.out.println("Entered '" + plateNo + "' via extreme fallback (last visible field).");
                }
            }
            
            try {
                driver.hideKeyboard();
            } catch (Exception ignored) {}
            
            Thread.sleep(1500); // UI pause to settle
            
        } catch (Exception e) {
            System.out.println("DEBUG: Error entering plate number: " + e.getMessage());
        }
    }

    /**
     * Select number of seats via the 'Select Number of seat' dropdown button.
     */
    public void selectSeats(String seats) {
        System.out.println("DEBUG: Selecting seats: " + seats);
        try {
            // Scroll to the Select Number of seat element
            try {
                driver.findElement(AppiumBy.androidUIAutomator(
                        "new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView(new UiSelector().descriptionContains(\"Select Number of seat\"))"));
                Thread.sleep(500);
            } catch (Exception ignored) {
            }

            WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//android.widget.Button[@content-desc='Select Number of seat'] | //*[@content-desc='Select Number of seat']")));
            dropdown.click();
            Thread.sleep(1000);
            WebElement option = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//*[@content-desc='" + seats + "' or @text='" + seats + "']")));
            option.click();
            System.out.println("Selected seats: " + seats);
            Thread.sleep(1500); // Explicit pause to confirm step
        } catch (Exception e) {
            System.out.println("DEBUG: Could not select seats: " + seats);
            e.printStackTrace();
        }
    }

    /**
     * Enter vehicle color into the Color text field.
     * Scrolls down first to reveal the field, then enters text.
     */
    public void selectColor(String color) {
        System.out.println("DEBUG: Entering vehicle color: " + color);
        // Scroll to bottom to reveal the Color field
        try {
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true)).scrollToEnd(3)"));
            Thread.sleep(500);
        } catch (Exception ignored) {
        }
        try {
            List<WebElement> fields = driver.findElements(AppiumBy.className("android.widget.EditText"));
            System.out.println("DEBUG: Found " + fields.size() + " EditText for color after scroll.");
            // First try to find a truly empty field
            for (int i = fields.size() - 1; i >= 0; i--) {
                String txt = fields.get(i).getText();
                if (txt == null || txt.isEmpty()) {
                    fields.get(i).click();
                    fields.get(i).clear();
                    fields.get(i).sendKeys(color);
                    System.out.println("Entered color at index " + i + ": " + color);
                    try { driver.hideKeyboard(); } catch (Exception ignored) {}
                    Thread.sleep(1500);  // Explicit pause to confirm step
                    return;
                }
            }
            // Fallback: type into the very last EditText (overwrite if needed)
            if (!fields.isEmpty()) {
                WebElement last = fields.get(fields.size() - 1);
                last.click();
                last.clear();
                last.sendKeys(color);
                System.out.println("Entered color (overwrite fallback): " + color);
                try { driver.hideKeyboard(); } catch (Exception ignored) {}
                Thread.sleep(1500);  // Explicit pause to confirm step
            } else {
                System.out.println("DEBUG: No EditText found for color after scroll.");
            }
        } catch (Exception e) {
            System.out.println("DEBUG: Could not enter color: " + e.getMessage());
        }
    }

    /**
     * Click the Save button.
     */
    public void clickSave() {
        System.out.println("DEBUG: Clicking Save button...");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId("Save"))).click();
            System.out.println("Clicked Save button.");
        } catch (Exception e) {
            try {
                wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[contains(@content-desc, 'Save') or contains(@text, 'Save')]"))).click();
                System.out.println("Clicked Save button via xpath.");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    // ==================== ADD DOCUMENTS PAGE ====================

    /**
     * Upload a document (RC or Driving License) by clicking the document section,
     * pushing the image via ADB, and selecting it.
     * 
     * @param documentName  The accessibility ID or text of the document (e.g.,
     *                      "RC", "Driving License")
     * @param localFilePath The local path to the document image
     * @param destFileName  The destination file name on the emulator
     */
    public void uploadDocument(String documentName, String localFilePath, String destFileName) {
        System.out.println("DEBUG: Uploading document '" + documentName + "' from: " + localFilePath);
        try {
            // Step 1: Push document to emulator using native Appium pushFile (OPTIONAL)
            try {
                System.out.println("DEBUG: Pushing document to emulator via Appium...");
                driver.pushFile("/sdcard/Download/" + destFileName, new java.io.File(localFilePath));
                Thread.sleep(2000);

                // Refresh media store
                try {
                    driver.executeScript("mobile: shell", java.util.Map.of(
                        "command", "am",
                        "args", java.util.List.of("broadcast", "-a", "android.intent.action.MEDIA_SCANNER_SCAN_FILE", "-d", "file:///sdcard/Download/" + destFileName)
                    ));
                } catch (Exception e) {
                    System.out.println("DEBUG: Media scanner broadcast skipped..");
                }
                Thread.sleep(1000);
            } catch (Exception pushEx) {
                System.out.println("DEBUG: Could not push document to emulator (File not found locally). Assuming image is already on the emulator!");
            }

            // Step 2: Click the 'Upload' button next to the specific document
            try {
                // Ensure we use the correct spelling for "Driving Licence" as it appears in the app
                String searchName = documentName;
                if (documentName.equalsIgnoreCase("Driving License")) {
                    searchName = "Driving Licen"; // avoid UK/US spelling issues
                }
                
                System.out.println("DEBUG: Looking for Upload button for " + searchName);
                WebElement uploadBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//android.widget.ImageView[contains(@content-desc, '" + searchName + "')]//android.widget.Button[@content-desc='Upload']"
                                + " | //*[contains(@content-desc, '" + searchName + "')]/..//*[@content-desc='Upload']")));
                uploadBtn.click();
                System.out.println("Clicked 'Upload' button next to " + documentName);
            } catch (Exception e) {
                System.out.println("DEBUG: Could not find specific Upload button for " + documentName + ", trying first available as fallback...");
                try {
                    WebElement uploadBtn = wait.until(ExpectedConditions.elementToBeClickable(
                            AppiumBy.accessibilityId("Upload")));
                    uploadBtn.click();
                } catch (Exception e2) {
                    System.out.println("DEBUG: Could not click Upload button for " + documentName + ": " + e2.getMessage());
                }
            }

            Thread.sleep(2000);

            // Step 3: Click 'Upload Documents' dotted area box
            try {
                WebElement uploadDocsArea = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//android.widget.ImageView[@content-desc='Upload Documents' or contains(@content-desc, 'Upload Documents')] | //*[@content-desc='Upload Documents']")));
                uploadDocsArea.click();
                System.out.println("Clicked big 'Upload Documents' dotted icon.");
            } catch (Exception e) {
                System.out.println("DEBUG: Could not find 'Upload Documents' icon. Assuming GALLERY might already be visible or a different UI flow.");
            }

            Thread.sleep(2000);

            // Step 4: Click 'GALLERY' bottom sheet
            try {
                WebElement galleryBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.accessibilityId("GALLERY")));
                galleryBtn.click();
                System.out.println("Clicked 'GALLERY' button.");
            } catch (Exception e) {
                System.out.println("DEBUG: Could not click 'GALLERY' button: " + e.getMessage());
            }

            Thread.sleep(3000);

            // Select the image from recent documents array view using
            // com.google.android.documentsui
            try {
                Thread.sleep(2000);
                WebElement thumb = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator(
                                "new UiSelector().resourceId(\"com.google.android.documentsui:id/icon_thumb\")")));
                thumb.click();
                System.out.println("Selected document image for " + documentName);
                Thread.sleep(2000);
            } catch (Exception e) {
                System.out.println("DEBUG: Could not select document image.");
            }

            System.out.println("Document '" + documentName + "' upload flow completed.");

        } catch (Exception e) {
            System.out.println("DEBUG: Error uploading document: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Set the expiry date for a document.
     * Tries accessibility ID first, then date picker interaction.
     * 
     * @param month e.g., "March"
     * @param day   e.g., "31"
     * @param year  e.g., "2026"
     */
    public void setExpiryDate(String month, String day, String year) {
        System.out.println("DEBUG: Setting expiry date: " + month + " " + day + " " + year);
        try {
            // Step 1: Click the Expiry Date field
            try {
                // From screenshot: The field area
                WebElement expiryField = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.androidUIAutomator("new UiSelector().className(\"android.view.View\").instance(12)")));
                expiryField.click();
            } catch (Exception e1) {
                try {
                    // Fallback from screenshot xpath
                    WebElement expiryField = wait.until(ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath(
                                    "//android.view.View[@content-desc=\"Driving Licence \"]/android.widget.ImageView")));
                    expiryField.click();
                } catch (Exception e2) {
                    System.out.println(
                            "DEBUG: Failed to click Expiry field using explicit locators. Falling back to text search.");
                    WebElement expiryField = wait.until(ExpectedConditions.elementToBeClickable(
                            AppiumBy.xpath("//*[contains(@content-desc, 'Expiry') or contains(@text, 'Expiry')]")));
                    expiryField.click();
                }
            }
            Thread.sleep(1500);

            // Step 2: Select the specific Date (e.g. 31, Tuesday, March 31, 2026)
            try {
                // Try to find the specific content-desc as shown in screenshot
                // e.g. "31, Tuesday, March 31, 2026"
                // Since we don't necessarily know the day of the week, we construct a partial
                // match
                String datePartialDesc = day + ", "; // Start with "31, "
                String datePartialDesc2 = month + " " + day + ", " + year; // "March 31, 2026"

                WebElement dateElement = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//android.widget.Button[contains(@content-desc, '" + datePartialDesc
                                + "') and contains(@content-desc, '" + datePartialDesc2 + "')]")));
                dateElement.click();
                System.out.println("Selected date successfully.");
            } catch (Exception e) {
                System.out.println("DEBUG: Failed to select specific date cell. Relying on default date.");
            }
            Thread.sleep(1000);

            // Step 3: Click OK button
            clickDateConfirmButton();

        } catch (Exception e) {
            System.out.println("DEBUG: Error setting expiry date: " + e.getMessage());
        }
    }

    /**
     * Click OK/Done/Confirm button on date picker.
     */
    private void clickDateConfirmButton() {
        try {
            // Try exact accessibility id from screenshot
            WebElement okBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId("OK")));
            okBtn.click();
            System.out.println("Clicked OK on date picker.");
            Thread.sleep(1000);
        } catch (Exception e) {
            try {
                // Fallback
                List<WebElement> confirmBtns = driver.findElements(
                        AppiumBy.xpath(
                                "//*[@content-desc='OK' or @text='OK' or @content-desc='Done' or @text='Done' or @content-desc='Confirm' or @text='Confirm']"));
                if (confirmBtns.size() > 0) {
                    confirmBtns.get(confirmBtns.size() - 1).click();
                    System.out.println("Clicked date confirm button fallback.");
                    Thread.sleep(1000);
                }
            } catch (Exception ignore) {
            }
        }
    }

    public void uploadRC(String rcFilePath, String expiryMonth, String expiryDay, String expiryYear) {
        System.out.println("--- Uploading RC Document ---");
        uploadDocument("RC", rcFilePath, "rc_document.png");

        // Step 6: Click Crop button
        try {
            System.out.println("DEBUG: Waiting for Crop button...");
            WebElement cropBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath(
                            "//android.widget.Button[@text='Crop' or @content-desc='Crop'] | //*[@resource-id='com.we1.driver:id/menu_crop'] | //*[@content-desc='Crop']")));
            cropBtn.click();
            System.out.println("Clicked Crop button via WebElement.");
        } catch (Exception e) {
            System.out.println(
                    "DEBUG: Could not click Crop button via WebElement. Trying ADB tap fallback at (950, 150) (Top right corner).");
            try {
                tapAtCoordinates(950, 150);
                System.out.println("Clicked Crop button via ADB tap.");
            } catch (Exception ex) {
                System.out.println("DEBUG: Failed to click Crop button via ADB: " + ex.getMessage());
            }
        }
        try {
            Thread.sleep(2000);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }

        enterProofNumber("PTNDEGFVSF");
        setExpiryDate(expiryMonth, expiryDay, expiryYear);
        clickUploadDocumentButton();
    }

    public void uploadAadhaar(String filePath, String expiryMonth, String expiryDay, String expiryYear) {
        System.out.println("--- Uploading Aadhaar Document ---");
        // Using "Adhaar" or "Aadhar" to match variations in spelling. 
        // We'll search for "Aadhar" to be safe.
        uploadDocument("Aadhar", filePath, "aadhaar_document.png");

        // Step 6: Click Crop button
        try {
            System.out.println("DEBUG: Waiting for Crop button...");
            WebElement cropBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath(
                            "//android.widget.Button[@text='Crop' or @content-desc='Crop'] | //*[@resource-id='com.we1.driver:id/menu_crop'] | //*[@content-desc='Crop']")));
            cropBtn.click();
            System.out.println("Clicked Crop button via WebElement.");
        } catch (Exception e) {
            System.out.println(
                    "DEBUG: Could not click Crop button via WebElement. Trying ADB tap fallback at (950, 150) (Top right corner).");
            try {
                tapAtCoordinates(950, 150);
                System.out.println("Clicked Crop button via ADB tap.");
            } catch (Exception ex) {
                System.out.println("DEBUG: Failed to click Crop button via ADB: " + ex.getMessage());
            }
        }
        try {
            Thread.sleep(2000);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }

        enterProofNumber("785412563214"); // Dummy Aadhaar number (12 digits)
        setExpiryDate(expiryMonth, expiryDay, expiryYear);
        clickUploadDocumentButton();
    }

    public void uploadDrivingLicense(String dlFilePath, String expiryMonth, String expiryDay, String expiryYear) {
        System.out.println("--- Uploading Driving License ---");
        uploadDocument("Driving License", dlFilePath, "driving_license.jpg");

        // Step 6: Click Crop button
        try {
            System.out.println("DEBUG: Waiting for Crop button...");
            WebElement cropBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath(
                            "//android.widget.Button[@text='Crop' or @content-desc='Crop'] | //*[@resource-id='com.we1.driver:id/menu_crop'] | //*[@content-desc='Crop']")));
            cropBtn.click();
            System.out.println("Clicked Crop button via WebElement.");
        } catch (Exception e) {
            System.out.println(
                    "DEBUG: Could not click Crop button via WebElement. Trying ADB tap fallback at (950, 150) (Top right corner).");
            try {
                tapAtCoordinates(950, 150);
                System.out.println("Clicked Crop button via ADB tap.");
            } catch (Exception ex) {
                System.out.println("DEBUG: Failed to click Crop button via ADB: " + ex.getMessage());
            }
        }
        try {
            Thread.sleep(2000);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }

        enterProofNumber("TN0120240001234"); // Sample 15-digit Indian Driving License number
        setExpiryDate(expiryMonth, expiryDay, expiryYear);
        clickUploadDocumentButton();
    }

    public void clickUploadDocumentButton() {
        System.out.println("DEBUG: Clicking Upload Document button...");
        try {
            WebElement uploadBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//android.widget.Button[@content-desc='Upload Documents' or @content-desc='Upload Document']")));
            uploadBtn.click();
            System.out.println("Clicked Upload Document button.");
            Thread.sleep(2000);
        } catch (Exception e) {
            System.out.println("DEBUG: Could not click Upload Document button: " + e.getMessage());
        }
    }

    /**
     * Click the Submit button on the Add Documents page.
     */
    public void clickSubmit() {
        System.out.println("DEBUG: Clicking Submit button...");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.accessibilityId("Submit"))).click();
            System.out.println("Clicked Submit button.");
        } catch (Exception e) {
            try {
                wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[contains(@content-desc, 'Submit') or contains(@text, 'Submit')]"))).click();
                System.out.println("Clicked Submit button via xpath.");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    // ==================== HELPER METHODS ====================

    /**
     * Enter Proof Number into the EditText field.
     */
    public void enterProofNumber(String proofNo) {
        System.out.println("DEBUG: Entering Proof Number: " + proofNo);
        try {
            WebElement proofField = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.className("android.widget.EditText")));
            proofField.click();
            proofField.clear();
            proofField.sendKeys(proofNo);
            System.out.println("Entered Proof Number.");
        } catch (Exception e) {
            System.out.println("DEBUG: Could not enter Proof Number via class name. Trying xpath... " + e.getMessage());
            try {
                WebElement proofField = wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//android.widget.EditText")));
                proofField.click();
                proofField.clear();
                proofField.sendKeys(proofNo);
            } catch (Exception e2) {
                System.out.println("DEBUG: Could not enter Proof Number: " + e2.getMessage());
            }
        }
        try { driver.hideKeyboard(); } catch(Exception ignored) {}
    }

    /**
     * Enter text into an EditText field by its index on the page.
     */
    private void enterFieldByIndex(int index, String value) {
        try {
            Thread.sleep(1000); // Give UI time to adjust before grabbing lists
            List<WebElement> editTexts = driver.findElements(AppiumBy.className("android.widget.EditText"));
            System.out.println("DEBUG: Found " + editTexts.size() + " EditText fields. Entering at index " + index);
            if (editTexts.size() > index) {
                WebElement field = editTexts.get(index);
                wait.until(ExpectedConditions.elementToBeClickable(field));
                field.click();
                field.clear();
                field.sendKeys(value);
                
                try {
                    driver.hideKeyboard();
                } catch (Exception ignored) {}
                
                Thread.sleep(1500); // Explicit pause to confirm step visually
                System.out.println("Entered '" + value + "' at field index " + index);
            } else {
                System.out.println(
                        "DEBUG: Not enough EditText fields. Expected index " + index + ", found " + editTexts.size());
            }
        } catch (Exception e) {
            System.out.println("DEBUG: Error entering field at index " + index + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
