package com.magnoliacollectivewellness.appium.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Helper for onboarding/questionnaire flow.
 */
public class OnboardingPage {
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final boolean isAndroid;

    public OnboardingPage(AppiumDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.isAndroid = driver.getCapabilities().getCapability("platformName").toString().equalsIgnoreCase("Android");
    }

    /**
     * Tap the “GET STARTED” button on the welcome screen.
     * Also handles any initial splash/language/environment selection screens.
     */
    public void startOnboarding() {
        try {
            // Priority 1: Handle Initial Splash/Environment Selection (e.g. "English",
            // "Test")
            String splashXpath = isAndroid
                    ? "//*[@text='English' or @text='Test' or @text='Skip']"
                    : "//XCUIElementTypeButton[@name='English' or @label='English' or @name='Test' or @label='Test']";
            List<WebElement> splashButtons = driver.findElements(AppiumBy.xpath(splashXpath));
            if (!splashButtons.isEmpty()) {
                splashButtons.get(0).click();
                System.out.println("✅ Handled initial splash/environment screen");
                Thread.sleep(1000);
            }

            // Priority 2: Get Started Button
            String xpath = isAndroid
                    ? "//*[(contains(@text,'GET STARTED') or contains(@text,'Get Started') or @content-desc='GET STARTED')]"
                    : "//XCUIElementTypeButton[@name='GET STARTED' or @label='GET STARTED']";
            List<WebElement> getStartedButtons = driver.findElements(AppiumBy.xpath(xpath));
            if (!getStartedButtons.isEmpty()) {
                getStartedButtons.get(0).click();
                System.out.println("✅ Clicked Get Started button");
                Thread.sleep(1500);
            }
        } catch (Exception e) {
            System.out.println("ℹ️ Onboarding start interaction: " + e.getMessage());
        }
    }

    private int tapAttempt = 0;

    public void completeOnboardingQuestionnaire() throws InterruptedException {
        int attempts = 0;
        int maxAttempts = 30; // Increased to 30 for Android tour + questions

        while (!isOnSignupStep() && attempts < maxAttempts) {
            System.out.println("🔄 Onboarding Loop Attempt: " + (attempts + 1));

            // Try to select an option
            boolean optionSelected = selectQuestionOption();
            Thread.sleep(1000);

            if (isContinueEnabled()) {
                clickContinue();
                Thread.sleep(2000);
            } else if (!optionSelected) {
                // If no option found by element, try coordinate tap and then continue
                System.out.println("ℹ️ No option found by locator, trying coordinate tap...");
                tapOnOptionArea();
                Thread.sleep(1000);
                if (isContinueEnabled()) {
                    clickContinue();
                    Thread.sleep(2000);
                } else {
                    System.out.println("ℹ️ Continue still not enabled, scrolling down...");
                    scrollDown();
                    Thread.sleep(1000);
                }
            } else {
                // Option was selected but continue not enabled - maybe multi-select or scroll
                // needed
                System.out.println("ℹ️ Option selected but Continue not enabled, scrolling...");
                scrollDown();
                Thread.sleep(1000);
                if (isContinueEnabled()) {
                    clickContinue();
                    Thread.sleep(2000);
                }
            }
            attempts++;

            // Safety break if we transition to the actual form
            if (isOnSignupStep()) {
                break;
            }
        }

        if (attempts >= maxAttempts) {
            System.out.println("⚠️ Reached max onboarding attempts - attempting to proceed anyway");
        }
    }

    private void scrollDown() {
        try {
            if (isAndroid) {
                int width = driver.manage().window().getSize().width;
                int height = driver.manage().window().getSize().height;

                java.util.Map<String, Object> args = new java.util.HashMap<>();
                args.put("left", width / 4);
                args.put("top", height / 2);
                args.put("width", width / 2);
                args.put("height", height / 4);
                args.put("direction", "down");
                args.put("percent", 0.75);

                driver.executeScript("mobile: scrollGesture", args);
            } else {
                java.util.Map<String, Object> args = new java.util.HashMap<>();
                args.put("direction", "down");
                driver.executeScript("mobile: scroll", args);
            }
            System.out.println("✅ Scrolled down");
        } catch (Exception e) {
            System.out.println("⚠️ Scroll failed: " + e.getMessage());
        }
    }

    private boolean selectQuestionOption() {
        try {
            String xpath;
            if (isAndroid) {
                xpath = "//android.widget.TextView[string-length(normalize-space(@text)) > 0 " +
                        "and string-length(normalize-space(@text)) < 60 " + // Avoid long descriptions
                        "and not(contains(@text,'?')) " +
                        "and not(contains(@text,\"Let's start with\")) " +
                        "and not(contains(@text,\"What brings you\")) " +
                        "and not(contains(@text,'Step')) " +
                        "and not(contains(@text,'of')) " +
                        "and not(contains(@text,'Continue')) " +
                        "and not(contains(@text,'CONTINUE')) " +
                        "and not(contains(@text,'Magnolia')) " +
                        "and not(contains(@text,'Race')) " +
                        "and not(contains(@text,'cultural background')) " +
                        "and not(contains(@text,'Select one')) " +
                        "and not(contains(@text,'Select all')) " +
                        "and not(contains(@text,'Choose your preferred language')) " +
                        "and not(contains(@text,'Welcome'))]";
            } else {
                // iOS: More specific to avoid clicking static headers
                xpath = "//*[(self::XCUIElementTypeStaticText or self::XCUIElementTypeButton) and string-length(normalize-space(@label)) > 0 "
                        +
                        "and not(contains(@label,'?')) " +
                        "and not(contains(@label,\"Let's start with\")) " +
                        "and not(contains(@label,\"What brings you\")) " +
                        "and not(contains(@label,'tailor this')) " +
                        "and not(contains(@label,'your space')) " +
                        "and not(contains(@label,'(Optional)')) " +
                        "and not(contains(@label,'Your name')) " +
                        "and not(contains(@label,'Preferred pronoun')) " +
                        "and not(contains(@label,'Country of residence')) " +
                        "and not(contains(@label,'Upload Photo')) " +
                        "and not(contains(@label,'Back')) " +
                        "and not(contains(@name,'chevron.left')) " +
                        "and not(contains(@label,'Step')) " +
                        "and not(contains(@label,'Continue')) " +
                        "and not(contains(@label,'CONTINUE')) " +
                        "and not(contains(@label,'Magnolia')) " +
                        "and not(contains(@label,'English')) " +
                        "and not(contains(@label,'Bahasa')) " +
                        "and not(contains(@label,'Test')) " +
                        "and not(contains(@label,'Welcome'))]";
            }
            List<WebElement> options = driver.findElements(AppiumBy.xpath(xpath));
            boolean clicked = false;

            for (WebElement option : options) {
                try {
                    if (option.isDisplayed()) {
                        String txt = option.getText();
                        option.click();
                        System.out.println("✅ Selected onboarding option: " + txt);
                        Thread.sleep(500);
                        clicked = true;
                        // For most questions, one click is enough to enable Continue
                        if (isContinueEnabled())
                            return true;
                    }
                } catch (Exception ignored) {
                }
            }
            return clicked;
        } catch (Exception e) {
            System.out.println("⚠️ Could not select onboarding option via element: " + e.getMessage());
            return false;
        }
    }

    private void tapOnOptionArea() {
        try {
            int width = driver.manage().window().getSize().width;
            int height = driver.manage().window().getSize().height;
            int x = width / 2;
            int baseY = (int) (height * 0.7); // Tapping lower part for language options
            int offset = (tapAttempt % 3) * (height / 10);
            int y = Math.min(baseY + offset, height - 100);

            java.util.Map<String, Object> args = new java.util.HashMap<>();
            if (isAndroid) {
                args.put("x", x);
                args.put("y", y);
                driver.executeScript("mobile: clickGesture", args);
            } else {
                args.put("x", x);
                args.put("y", y);
                driver.executeScript("mobile: tap", args);
            }
            tapAttempt++;
            Thread.sleep(1000);
            System.out.println("✅ Tapped screen at coordinates (" + x + "," + y + ")");
        } catch (Exception e) {
            System.out.println("⚠️ Coordinate tap failed: " + e.getMessage());
        }
    }

    private void clickContinue() {
        try {
            String xpath = isAndroid
                    ? "//*[(contains(@text,'Continue') or contains(@text,'CONTINUE') or contains(@text,'Next') or contains(@text,'NEXT') or contains(@text,'GET STARTED') or contains(@text,'Get Started'))]"
                    : "//*[@label='Continue' or @name='Continue' or @label='CONTINUE' or @label='Next' or @label='NEXT']";
            WebElement continueBtn = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath(xpath)));
            continueBtn.click();
            System.out.println("✅ Clicked Continue button");
        } catch (Exception e) {
            System.out.println("⚠️ Continue button not found or not clickable: " + e.getMessage());
        }
    }

    private boolean isContinueEnabled() {
        try {
            String xpath;
            if (isAndroid) {
                xpath = "//*[(contains(@text,'Continue') or contains(@text,'CONTINUE') or contains(@text,'Next') or contains(@text,'NEXT') or contains(@text,'GET STARTED') or contains(@text,'Get Started'))]";
            } else {
                xpath = "//*[@label='Continue' or @name='Continue' or @label='CONTINUE' or @label='Next' or @label='NEXT']";
            }
            List<WebElement> buttons = driver.findElements(AppiumBy.xpath(xpath));
            if (buttons.isEmpty())
                return false;

            WebElement btn = buttons.get(0);
            if (isAndroid) {
                String enabled = btn.getAttribute("enabled");
                String clickable = btn.getAttribute("clickable");
                // On Android, we'll be more flexible since sometimes clickable/enabled
                // attributes aren't perfect
                return btn.isDisplayed() && ("true".equals(enabled) || "true".equals(clickable));
            } else {
                return btn.isDisplayed() && btn.isEnabled();
            }
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isOnSignupStep() {
        try {
            // Priority 1: Marker text
            String xpath = isAndroid
                    ? "//android.widget.TextView[@text='Your name']"
                    : "//XCUIElementTypeStaticText[@label='Your name']";
            List<WebElement> markers = driver.findElements(AppiumBy.xpath(xpath));
            if (!markers.isEmpty() && markers.get(0).isDisplayed()) {
                return true;
            }

            // Priority 2: Fallback to EditText presence on Android
            if (isAndroid) {
                List<WebElement> editTexts = driver.findElements(AppiumBy.className("android.widget.EditText"));
                if (!editTexts.isEmpty()) {
                    System.out.println("🚩 Signup Step detected via EditText presence");
                    return true;
                }
            }
            return false;
        } catch (Exception ignored) {
            return false;
        }
    }
}
