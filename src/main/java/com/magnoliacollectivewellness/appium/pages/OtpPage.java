package com.magnoliacollectivewellness.appium.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.ArrayList;

/**
 * OTP verification helper.
 */
public class OtpPage {
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final boolean isAndroid;

    public OtpPage(AppiumDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.isAndroid = driver.getCapabilities().getCapability("platformName").toString().equalsIgnoreCase("Android");
    }

    public void enterOtp(String otp) {
        try {
            if (isAndroid) {
                String locator = "android.widget.EditText";
                List<WebElement> otpFields = driver.findElements(AppiumBy.className(locator));
                int index = 0;
                for (char digit : otp.toCharArray()) {
                    if (index >= otpFields.size())
                        break;
                    WebElement field = otpFields.get(index);
                    field.click();
                    Thread.sleep(200);
                    field.clear();
                    field.sendKeys(String.valueOf(digit));
                    index++;
                }
            } else {
                // Wait for transition
                Thread.sleep(3000);

                List<WebElement> otpFields = new ArrayList<>();
                for (int i = 0; i < 5; i++) {
                    // Search for both standard and secure text fields
                    List<WebElement> standardFields = driver
                            .findElements(AppiumBy.className("XCUIElementTypeTextField"));
                    List<WebElement> secureFields = driver
                            .findElements(AppiumBy.className("XCUIElementTypeSecureTextField"));

                    otpFields = new ArrayList<>();
                    otpFields.addAll(standardFields);
                    otpFields.addAll(secureFields);

                    // Filter out non-OTP fields if possible, or assume 4-digit OTP
                    if (otpFields.size() >= 4) {
                        break;
                    }
                    Thread.sleep(1000);
                }

                System.out.println("✅ Found " + otpFields.size() + " OTP fields");

                if (otpFields.size() < 4) {
                    throw new RuntimeException("⚠️ Expected at least 4 OTP fields, found: " + otpFields.size());
                }

                // Enter OTP digit by digit into each field
                int index = 0;
                for (char digit : otp.toCharArray()) {
                    if (index >= otpFields.size()) {
                        break;
                    }
                    WebElement field = otpFields.get(index);
                    field.click();
                    Thread.sleep(300);
                    field.sendKeys(String.valueOf(digit));
                    System.out.println("✅ Entered digit " + (index + 1) + ": " + digit);
                    Thread.sleep(200);
                    index++;
                }

                System.out.println("✅ All OTP digits entered");
                // Wait for OTP to be processed
                Thread.sleep(1000);
            }
        } catch (Exception e) {
            throw new RuntimeException("⚠️ Unable to enter OTP: " + e.getMessage(), e);
        }
    }

    public void submitOtp() {
        try {
            String xpath = isAndroid
                    ? "//*[(contains(@text,'Verify') or contains(@text,'VERIFY')) and @clickable='true']"
                    : "//XCUIElementTypeButton[@name='Verify' or @label='Verify' or @name='VERIFY' or @label='VERIFY']";

            if (!isAndroid) {
                try {
                    driver.findElement(AppiumBy.xpath("//XCUIElementTypeButton[@name='Done']")).click();
                    System.out.println("✅ Keyboard dismissed (iOS - Done button)");
                    Thread.sleep(500);
                } catch (Exception ignored) {
                    try {
                        // Tap on a static text to dismiss keyboard
                        driver.findElement(AppiumBy.className("XCUIElementTypeStaticText")).click();
                        System.out.println("✅ Keyboard dismissed (iOS - Tapped outside)");
                        Thread.sleep(500);
                    } catch (Exception e) {
                        System.out.println("⚠️ Could not dismiss keyboard: " + e.getMessage());
                    }
                }
            }

            // Wait for Verify button to become clickable (may need time for OTP validation)
            System.out.println("⏳ Waiting for Verify button to become clickable...");

            // Debug: Dump page source to see button state
            System.out.println("DEBUG - Page source before Verify click:");
            List<WebElement> allElements = driver.findElements(AppiumBy.xpath("//*"));
            for (WebElement el : allElements) {
                String name = el.getAttribute("name");
                String label = el.getAttribute("label");
                String enabled = el.getAttribute("enabled");
                String visible = el.getAttribute("visible");
                if ((name != null && (name.contains("Verify") || name.contains("verify"))) ||
                        (label != null && (label.contains("Verify") || label.contains("verify")))) {
                    System.out.println("Found Verify element: " + el.getTagName() +
                            " name=" + name +
                            " label=" + label +
                            " enabled=" + enabled +
                            " visible=" + visible);
                }
            }

            // Try to find and click the button even if not "clickable"
            WebElement verifyBtn = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath(xpath)));
            System.out.println("✅ Found Verify button, attempting click...");
            verifyBtn.click();
            System.out.println("✅ OTP Submitted");

            // Wait for transition after OTP submission
            Thread.sleep(2000);
        } catch (Exception e) {
            throw new RuntimeException("⚠️ Could not click OTP verify button: " + e.getMessage(), e);
        }
    }
}
