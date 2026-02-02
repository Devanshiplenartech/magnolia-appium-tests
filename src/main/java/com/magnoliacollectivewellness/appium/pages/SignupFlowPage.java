package com.magnoliacollectivewellness.appium.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Collections;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

/**
 * Handles the signup steps (Step 1 → Step 3).
 */
public class SignupFlowPage {
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final boolean isAndroid;

    public SignupFlowPage(AppiumDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.isAndroid = driver.getCapabilities().getCapability("platformName").toString().equalsIgnoreCase("Android");
    }

    public void fillStep1(String firstName, String lastName) {
        try {
            // Wait for transition to complete
            Thread.sleep(2000);

            String locator = isAndroid ? "android.widget.EditText" : "XCUIElementTypeTextField";
            List<WebElement> editTexts = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(
                    AppiumBy.className(locator)));

            if (editTexts.size() >= 2) {
                WebElement first = editTexts.get(0);
                first.click();
                first.clear();
                first.sendKeys(firstName);

                WebElement last = editTexts.get(1);
                last.click();
                last.clear();
                last.sendKeys(lastName);
            } else if (!editTexts.isEmpty()) {
                // Handle single "Your name" field
                WebElement nameField = editTexts.get(0);
                nameField.click();
                nameField.clear();
                nameField.sendKeys(firstName + " " + lastName);
            }
            clickContinue();
            System.out.println("✅ Step 1 (Name) filled and Continue clicked.");
        } catch (Exception e) {
            throw new RuntimeException("⚠️ Form filling failed: " + e.getMessage(), e);
        }
    }

    public void fillCreateAccount(String email, String phone, String password) {
        try {
            // Email
            String emailXpath = isAndroid ? "//*[contains(@text,'email')]/ancestor-or-self::android.widget.EditText"
                    : "//XCUIElementTypeTextField[@value='Enter your email address']";
            WebElement emailField = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(emailXpath)));
            emailField.click();
            // emailField.clear(); // Removing clear() as it may reset placeholder state on
            // iOS
            emailField.sendKeys(email);
            System.out.println("✅ Typed Email");

            // Phone
            String phoneXpath = isAndroid ? "//*[contains(@text,'phone')]/ancestor-or-self::android.widget.EditText"
                    : "//XCUIElementTypeTextField[@value='Enter your phone number']";
            WebElement phoneField = driver.findElement(AppiumBy.xpath(phoneXpath));
            phoneField.click();
            // phoneField.clear();
            phoneField.sendKeys(phone);
            System.out.println("✅ Typed Phone");

            // Password
            String passXpath = isAndroid ? "//*[contains(@text,'password')]/ancestor-or-self::android.widget.EditText"
                    : "//XCUIElementTypeSecureTextField[@value='Enter your password']";
            WebElement passField = driver.findElement(AppiumBy.xpath(passXpath));
            passField.click();
            // passField.clear();
            passField.sendKeys(password);
            System.out.println("✅ Typed Password");

            // Hide keyboard if needed using basic interaction or helper if available
            // For now, relying on clicking 'Sign Up' which might fail if keyboard overlaps.
            // But usually clicking another field dismisses, or we can tap "Done".
            try {
                if (!isAndroid) {
                    driver.findElement(AppiumBy.xpath("//XCUIElementTypeButton[@name='Done']")).click();
                }
            } catch (Exception ignored) {
            }

            // Click Terms Checkbox
            try {
                String checkboxXpath = isAndroid ? "//android.widget.CheckBox"
                        : "//XCUIElementTypeButton[@name='square']";
                WebElement checkbox = driver.findElement(AppiumBy.xpath(checkboxXpath));
                checkbox.click();
                System.out.println("✅ Clicked Terms Checkbox");
                Thread.sleep(500);
            } catch (Exception e) {
                System.out.println("⚠️ Could not click Terms checkbox: " + e.getMessage());
            }

            clickContinue(); // Clicks "Sign Up" based on updated locator
            System.out.println("✅ Create Account filled and Sign Up clicked.");
        } catch (Exception e) {
            throw new RuntimeException("⚠️ Create Account failed: " + e.getMessage(), e);
        }
    }

    public void selectAgeRange(String ageRange) {
        try {
            String xpath = isAndroid
                    ? "//*[contains(@text,'" + ageRange + "')]"
                    : "//*[(contains(@name,'" + ageRange + "') or contains(@label,'" + ageRange
                            + "') or contains(@value,'" + ageRange + "'))]";
            WebElement ageButton = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(xpath)));
            ageButton.click();
            Thread.sleep(500);
            System.out.println("✅ Selected age range: " + ageRange);
        } catch (Exception e) {
            throw new RuntimeException("⚠️ Could not select age range '" + ageRange + "': " + e.getMessage(), e);
        }
    }

    public void selectPreferredPronoun(String pronoun) {
        try {
            String xpath = isAndroid
                    ? "//*[contains(@text,'" + pronoun + "')]"
                    : "//*[(contains(@name,'" + pronoun + "') or contains(@label,'" + pronoun
                            + "') or contains(@value,'" + pronoun + "'))]";
            WebElement pronounButton = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(xpath)));
            pronounButton.click();
            Thread.sleep(1000);
            clickContinue();
            System.out.println("✅ Selected pronoun: " + pronoun + " and clicked Continue.");
        } catch (Exception e) {
            throw new RuntimeException("⚠️ Could not select pronoun '" + pronoun + "': " + e.getMessage(), e);
        }
    }

    public void selectCountry(String country) {
        try {
            // Determine the field trigger
            String fieldXpath;
            if (isAndroid) {
                fieldXpath = "//*[@content-desc='Dropdown'] | //android.widget.TextView[contains(@text,'+')] | //android.widget.EditText[contains(@text,'Select Country') or contains(@hint,'Select country') or contains(@text,'Select country')]";
            } else {
                // iOS: Look for Phone Code button (e.g. "🇮🇳, +91") or legacy text field
                fieldXpath = "//XCUIElementTypeButton[contains(@name, '+')] | //XCUIElementTypeTextField[contains(@value,'Select Country')]";
            }

            WebElement dropdownField = null;
            for (int i = 0; i < 5; i++) {
                try {
                    dropdownField = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(fieldXpath)));
                    if (dropdownField.isDisplayed()) {
                        break;
                    }
                } catch (Exception e) {
                    // Not found, scroll
                }
                System.out.println("🔄 Scrolling down to find Country Trigger...");
                scrollDown();
            }
            if (dropdownField == null) {
                dropdownField = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(fieldXpath)));
            }
            dropdownField.click();
            Thread.sleep(1500);

            String optionXpath = isAndroid
                    ? "//android.widget.TextView[contains(@text,'" + country + "')]"
                    : "//XCUIElementTypeStaticText[contains(@name,'" + country + "') or contains(@label,'" + country
                            + "')] | //XCUIElementTypeButton[contains(@name,'" + country + "') or contains(@label,'"
                            + country + "')]";

            // Loop to find element with scroll
            WebElement countryOption = null;
            // US is far down, need more scrolls
            int maxScrolls = 25;
            for (int i = 0; i < maxScrolls; i++) {
                try {
                    countryOption = driver.findElement(AppiumBy.xpath(optionXpath));
                    if (countryOption.isDisplayed()) {
                        System.out.println("✅ Found country option: " + country);
                        break;
                    }
                } catch (Exception e) {
                    // Not found, scroll
                }

                System.out.println("🔄 Scrolling down to find country... (" + (i + 1) + "/" + maxScrolls + ")");
                scrollDown();
                Thread.sleep(500);
            }
            if (countryOption == null) {
                countryOption = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(optionXpath)));
            }
            countryOption.click();
            Thread.sleep(500);
        } catch (Exception e) {
            System.out.println("⚠️ PAGE SOURCE DUMP:\n" + driver.getPageSource());
            throw new RuntimeException("⚠️ Could not select country '" + country + "': " + e.getMessage(), e);
        }
    }

    private void scrollDown() {
        try {
            int startX = driver.manage().window().getSize().width / 2;
            int startY = (int) (driver.manage().window().getSize().height * 0.75);
            int endY = (int) (driver.manage().window().getSize().height * 0.25);

            PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
            Sequence scroll = new Sequence(finger, 1);
            scroll.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
            scroll.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
            scroll.addAction(
                    finger.createPointerMove(Duration.ofMillis(600), PointerInput.Origin.viewport(), startX, endY));
            scroll.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

            driver.perform(Collections.singletonList(scroll));
        } catch (Exception e) {
            System.out.println("⚠️ Scroll failed: " + e.getMessage());
        }
    }

    private void selectFirstOption() {
        try {
            String xpath = isAndroid
                    ? "//*[@clickable='true' and (self::android.view.ViewGroup or self::android.view.View or self::android.widget.TextView)]"
                    : "//XCUIElementTypeCell | //XCUIElementTypeButton";
            List<WebElement> clickableViews = driver.findElements(AppiumBy.xpath(xpath));
            for (WebElement view : clickableViews) {
                if (view.isDisplayed()) {
                    view.click();
                    Thread.sleep(500);
                    return;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("⚠️ Could not select signup option: " + e.getMessage(), e);
        }
    }

    private void clickContinue() {
        try {
            String xpath = isAndroid
                    ? "//*[(contains(@text,'Continue') or contains(@text,'CONTINUE') or contains(@text,'Sign Up') or contains(@text,'Next') or contains(@text,'Get Started'))]"
                    : "//*[@label='Continue' or @name='Continue' or @label='CONTINUE' or @label='Sign Up' or @name='Sign Up' or @label='Next' or @name='Next' or @label='Get Started' or @name='Get Started' or @label='Finish' or @name='Finish' or @label='Done' or @name='Done']";
            WebElement continueBtn = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.xpath(xpath)));
            continueBtn.click();
            Thread.sleep(1500);
        } catch (Exception e) {
            throw new RuntimeException("⚠️ Continue/Sign Up button not found: " + e.getMessage(), e);
        }
    }

    public void finalizeSignup() {
        System.out.println("⏳ Waiting for post-OTP transition...");
        try {
            Thread.sleep(3000);

            // Try to click Continue button if it exists (optional)
            try {
                clickContinue();
                System.out.println("✅ Clicked post-OTP Continue button");
            } catch (Exception e) {
                System.out.println("ℹ️ No Continue button found after OTP - may have auto-transitioned");
            }

            // Handle potential system permission dialogs (Notifications, etc)
            Thread.sleep(1000);
            try {
                if (isAndroid) {
                    // Android permission buttons
                    List<WebElement> allowButtons = driver.findElements(AppiumBy.xpath(
                            "//*[@text='Allow' or @text='ALLOW' or @text='While using the app']"));
                    if (!allowButtons.isEmpty()) {
                        allowButtons.get(0).click();
                        System.out.println("✅ Accepted Android permission dialog");
                        Thread.sleep(500);
                    }
                } else {
                    // iOS permission buttons
                    List<WebElement> allowButtons = driver.findElements(AppiumBy.xpath(
                            "//XCUIElementTypeButton[@name='Allow' or @label='Allow' or @name='OK']"));
                    if (!allowButtons.isEmpty()) {
                        allowButtons.get(0).click();
                        System.out.println("✅ Accepted iOS permission dialog");
                        Thread.sleep(500);
                    }
                }
            } catch (Exception e) {
                System.out.println("ℹ️ No permission dialogs to handle");
            }

            // One more check for a final continue button if the first one was just a
            // transition
            Thread.sleep(1000);
            try {
                clickContinue();
                System.out.println("✅ Clicked final Continue button");
            } catch (Exception e) {
                System.out.println("ℹ️ No final Continue button - signup finalization complete");
            }

        } catch (Exception e) {
            System.out.println("⚠️ Error during signup finalization: " + e.getMessage());
            // Don't throw - finalization is best-effort
        }
    }
}
