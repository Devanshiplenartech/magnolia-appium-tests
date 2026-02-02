package com.magnoliacollectivewellness.appium.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;
import java.util.List;

/**
 * Home Page Object Model
 */
public class HomePage {
    private final AppiumDriver driver;
    private final WebDriverWait wait;
    private final boolean isAndroid;

    public HomePage(AppiumDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        this.isAndroid = driver.getCapabilities().getCapability("platformName").toString().equalsIgnoreCase("Android");
    }

    /**
     * Get home screen indicator - looks for "Welcome" text or "Home" in bottom
     * navigation
     */
    public WebElement getHomeScreenIndicator() {
        if (isAndroid) {
            try {
                // Strategy 1: Look for "Welcome" text (Welcome, username or Welcome back,
                // username)
                return wait.until(ExpectedConditions.presenceOfElementLocated(
                        AppiumBy.xpath("//*[contains(@text, 'Welcome') or contains(@text, 'welcome')]")));
            } catch (Exception e1) {
                try {
                    // Strategy 2: Look for "Home" in bottom navigation
                    return wait.until(ExpectedConditions.presenceOfElementLocated(
                            AppiumBy.xpath("//*[@text='Home' or @text='HOME']")));
                } catch (Exception e2) {
                    // Strategy 3: Look for "Upcoming Appointments" or "Create Appointment" text
                    return wait.until(ExpectedConditions.presenceOfElementLocated(
                            AppiumBy.xpath("//*[contains(@text, 'Appointment') or contains(@text, 'appointment')]")));
                }
            }
        } else {
            // iOS - Try multiple strategies
            System.out.println("⏳ Looking for Home screen indicator...");

            try {
                // Strategy 1: Welcome text
                return wait.until(ExpectedConditions.presenceOfElementLocated(
                        AppiumBy.xpath(
                                "//XCUIElementTypeStaticText[contains(@name, 'Welcome') or contains(@label, 'Welcome')]")));
            } catch (Exception e1) {
                System.out.println("ℹ️ No Welcome text found, trying other strategies...");

                try {
                    // Strategy 2: Home button in bottom navigation
                    return wait.until(ExpectedConditions.presenceOfElementLocated(
                            AppiumBy.xpath("//XCUIElementTypeButton[@name='Home' or @label='Home']")));
                } catch (Exception e2) {
                    System.out.println("ℹ️ No Home button found, trying appointment text...");

                    try {
                        // Strategy 3: Appointment-related text
                        return wait.until(ExpectedConditions.presenceOfElementLocated(
                                AppiumBy.xpath(
                                        "//XCUIElementTypeStaticText[contains(@name, 'Appointment') or contains(@label, 'Appointment')]")));
                    } catch (Exception e3) {
                        System.out.println("ℹ️ No Appointment text found, dumping page source...");

                        // Debug: Dump page source to see what's actually on screen
                        System.out.println("DEBUG - Home Screen Page Source:");
                        List<WebElement> allElements = driver.findElements(AppiumBy.xpath("//*"));
                        for (WebElement el : allElements) {
                            String name = el.getAttribute("name");
                            String label = el.getAttribute("label");
                            String type = el.getTagName();
                            if (name != null && !name.isEmpty()) {
                                System.out.println(type + " name=" + name);
                            } else if (label != null && !label.isEmpty()) {
                                System.out.println(type + " label=" + label);
                            }
                        }

                        // Strategy 4: Any navigation button (fallback)
                        return wait.until(ExpectedConditions.presenceOfElementLocated(
                                AppiumBy.xpath("//XCUIElementTypeButton | //XCUIElementTypeTabBar")));
                    }
                }
            }
        }
    }

    /**
     * Get "Home" button in bottom navigation
     */
    public WebElement getHomeButton() {
        if (isAndroid) {
            return wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//*[@text='Home' or @text='HOME']")));
        } else {
            return wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//XCUIElementTypeButton[@name='Home']")));
        }
    }

    /**
     * Get "Appointments" button in bottom navigation
     */
    public WebElement getAppointmentsButton() {
        if (isAndroid) {
            return wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath(
                            "//*[@text='Appointment' or @text='APPOINTMENT' or contains(@text, 'Appointment')]")));
        } else {
            return wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//XCUIElementTypeButton[@name='Appointment']")));
        }
    }

    /**
     * Get "Progress" button in bottom navigation
     */
    public WebElement getProgressButton() {
        if (isAndroid) {
            return wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//*[@text='Progress' or @text='PROGRESS']")));
        } else {
            return wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//XCUIElementTypeButton[@name='Progress']")));
        }
    }

    /**
     * Get "More" button in bottom navigation
     */
    public WebElement getMoreButton() {
        if (isAndroid) {
            return wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//*[@text='More' or @text='MORE']")));
        } else {
            return wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//XCUIElementTypeButton[@name='More']")));
        }
    }

    /**
     * Get profile picture/button
     */
    public WebElement getProfileButton() {
        if (isAndroid) {
            // Profile is usually an icon or image, try to find by content description or
            try {
                return wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//*[@content-desc='Profile' or @content-desc='profile']")));
            } catch (Exception e) {
                // Try finding near "Welcome" text
                return wait.until(ExpectedConditions.elementToBeClickable(
                        AppiumBy.xpath("//android.widget.ImageView | //android.view.View")));
            }
        } else {
            return wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//XCUIElementTypeButton[@name='Profile']")));
        }
    }

    /**
     * Wait for home page to load
     */
    public void waitForHomePage() {
        getHomeScreenIndicator();
    }

    /**
     * Check if home page is displayed
     * Uses multiple strategies to verify we're on the home screen
     */
    public boolean isHomePageDisplayed() {
        try {
            List<WebElement> welcomeElements;
            if (isAndroid) {
                welcomeElements = driver.findElements(
                        AppiumBy.xpath("//*[contains(@text, 'Welcome') or contains(@text, 'welcome')]"));
            } else {
                welcomeElements = driver.findElements(AppiumBy.xpath(
                        "//XCUIElementTypeStaticText[contains(@name, 'Welcome') or contains(@label, 'Welcome')]"));
            }

            if (!welcomeElements.isEmpty() && welcomeElements.get(0).isDisplayed()) {
                System.out.println("✅ Found Welcome text - Home page detected");
                return true;
            }

            // Strategy 2: Check for Home in bottom navigation
            List<WebElement> homeNavElements;
            if (isAndroid) {
                homeNavElements = driver.findElements(AppiumBy.xpath("//*[@text='Home' or @text='HOME']"));
            } else {
                homeNavElements = driver
                        .findElements(AppiumBy.xpath("//XCUIElementTypeButton[@name='Home' or @label='Home']"));
            }

            if (!homeNavElements.isEmpty() && homeNavElements.get(0).isDisplayed()) {
                System.out.println("✅ Found Home navigation - Home page detected");
                return true;
            }

            // Strategy 3: Check for appointment-related text
            List<WebElement> appointmentElements;
            if (isAndroid) {
                appointmentElements = driver.findElements(
                        AppiumBy.xpath("//*[contains(@text, 'Appointment') or contains(@text, 'appointment')]"));
            } else {
                appointmentElements = driver.findElements(AppiumBy.xpath(
                        "//XCUIElementTypeStaticText[contains(@name, 'Appointment') or contains(@label, 'Appointment')]"));
            }

            if (!appointmentElements.isEmpty() && appointmentElements.get(0).isDisplayed()) {
                System.out.println("✅ Found Appointment text - Home page detected");
                return true;
            }
            return false;
        } catch (Exception e) {
            System.out.println("⚠️ Error checking home page: " + e.getMessage());
            return false;
        }
    }

    /**
     * Navigate to appointments
     */
    public void navigateToAppointments() {
        getAppointmentsButton().click();
    }

    /**
     * Navigate to progress
     */
    public void navigateToProgress() {
        getProgressButton().click();
    }

    /**
     * Navigate to more
     */
    public void navigateToMore() {
        getMoreButton().click();
    }

    /**
     * Navigate to profile
     */
    public void navigateToProfile() {
        getProfileButton().click();
    }

    // ==========================================
    // Upcoming Appointments Section
    // ==========================================

    public WebElement getCreateAppointmentButton() {
        if (isAndroid) {
            return wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath(
                            "//*[contains(@text, 'Create Appointment') or contains(@content-desc, 'Create Appointment')]")));
        } else {
            return wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//XCUIElementTypeStaticText[@name='Create Appointment']")));
        }
    }

    public void clickCreateAppointment() {
        getCreateAppointmentButton().click();
    }

    public WebElement getGoPremiumCard() {
        if (isAndroid) {
            return wait.until(ExpectedConditions.presenceOfElementLocated(
                    AppiumBy.xpath("//*[contains(@text, 'Go Premium') or contains(@text, 'Upgrade')]")));
        } else {
            return wait.until(ExpectedConditions.presenceOfElementLocated(
                    AppiumBy.xpath("//XCUIElementTypeStaticText[@name='Go Premium']")));
        }
    }

    public void clickGoPremium() {
        getGoPremiumCard().click();
    }

    // ==========================================
    // My Progress Section
    // ==========================================

    /**
     * Click a specific progress category
     * 
     * @param categoryName Name of the category (e.g., "Nutrition", "Sleep",
     *                     "Exercise")
     */
    public void clickProgressCategory(String categoryName) {
        WebElement categoryElement;
        if (isAndroid) {
            categoryElement = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//*[contains(@text, '" + categoryName + "') or contains(@content-desc, '"
                            + categoryName + "')]")));
        } else {
            // iOS often uses the name or label
            categoryElement = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//XCUIElementTypeStaticText[@name='" + categoryName
                            + "'] | //XCUIElementTypeButton[contains(@name, '" + categoryName + "')]")));
        }
        categoryElement.click();
    }

    // ==========================================
    // Goals Section
    // ==========================================

    public void clickGoalsSeeAll() {
        WebElement seeAllBtn;
        if (isAndroid) {
            seeAllBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//*[@text='See All' or @text='SEE ALL']")));
        } else {
            seeAllBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//XCUIElementTypeButton[@name='See All']")));
        }
        seeAllBtn.click();
    }

    public void clickGoalCard(String goalName) {
        WebElement goalCard;
        if (isAndroid) {
            goalCard = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//*[contains(@text, '" + goalName + "')]")));
        } else {
            goalCard = wait.until(ExpectedConditions.elementToBeClickable(
                    AppiumBy.xpath("//XCUIElementTypeStaticText[contains(@name, '" + goalName + "')]")));
        }
        goalCard.click();
    }
}
