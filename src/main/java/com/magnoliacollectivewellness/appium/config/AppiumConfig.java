package com.magnoliacollectivewellness.appium.config;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;

import java.net.URL;
import java.time.Duration;

/**
 * Appium Configuration
 * Creates AppiumDriver instances for Android & iOS
 * using TestConfig values
 */
public class AppiumConfig {

        /**
         * Entry point to create driver
         */
        public static AppiumDriver createDriver() throws Exception {
                TestConfig.printConfiguration();

                URL serverUrl = new URL(TestConfig.APPIUM_SERVER_URL);

                if (TestConfig.isAndroid()) {
                        return createAndroidDriver(serverUrl);
                } else {
                        return createIOSDriver(serverUrl);
                }
        }

        // ═══════════════════════════════════════════════════════════════
        // 🤖 ANDROID DRIVER
        // ═══════════════════════════════════════════════════════════════

        private static AndroidDriver createAndroidDriver(URL serverUrl) {
                System.out.println("\n🤖 === ANDROID DRIVER SETUP ===");

                UiAutomator2Options options = new UiAutomator2Options()
                                .setPlatformName("Android")
                                .setAutomationName("UiAutomator2")
                                .setDeviceName(TestConfig.getDeviceName())
                                .setUdid(TestConfig.getUdid())
                                .setPlatformVersion(TestConfig.getPlatformVersion())
                                .setApp(TestConfig.getAppPath()) // 🔴 WAS MISSING
                                .setAppPackage(TestConfig.ANDROID_APP_PACKAGE)
                                .setAppActivity(TestConfig.ANDROID_APP_ACTIVITY)
                                .setNoReset(TestConfig.NO_RESET)
                                .setNewCommandTimeout(Duration.ofSeconds(TestConfig.COMMAND_TIMEOUT_SECONDS));

                // Optional but useful (from your JSON)
                options.setCapability("appium:connectHardwareKeyboard", true);

                System.out.println("✅ Android Driver Ready");
                return new AndroidDriver(serverUrl, options);
        }

        // ═══════════════════════════════════════════════════════════════
        // 🍎 iOS DRIVER
        // ═══════════════════════════════════════════════════════════════

        private static IOSDriver createIOSDriver(URL serverUrl) {
                System.out.println("\n🍎 === iOS DRIVER SETUP ===");

                XCUITestOptions options = new XCUITestOptions()
                                .setPlatformName("iOS")
                                .setAutomationName("XCUITest")
                                .setDeviceName(TestConfig.getDeviceName())
                                .setPlatformVersion(TestConfig.getPlatformVersion())
                                .setApp(TestConfig.getAppPath())
                                .setBundleId(TestConfig.IOS_BUNDLE_ID)
                                .setNoReset(TestConfig.NO_RESET)
                                .setNewCommandTimeout(Duration.ofSeconds(TestConfig.IOS_NEW_COMMAND_TIMEOUT));

                // Set UDID only when needed
                if (!"auto".equalsIgnoreCase(TestConfig.getUdid())) {
                        options.setUdid(TestConfig.getUdid());
                }

                // ✅ FROM YOUR JSON
                options.setWdaLaunchTimeout(Duration.ofMillis(TestConfig.IOS_WDA_LAUNCH_TIMEOUT));
                options.setWdaConnectionTimeout(Duration.ofMillis(TestConfig.IOS_WDA_CONNECTION_TIMEOUT));
                options.setCapability("appium:ioInstallPause",TestConfig.IOS_IO_INSTALL_PAUSE);
                System.out.println("✅ iOS Driver Ready");
                return new IOSDriver(serverUrl, options);
        }
}



//
//
//package com.magnoliacollectivewellness.appium.config;
//
//import io.appium.java_client.AppiumDriver;
//import io.appium.java_client.android.AndroidDriver;
//import io.appium.java_client.android.options.UiAutomator2Options;
//import io.appium.java_client.ios.IOSDriver;
//import io.appium.java_client.ios.options.XCUITestOptions;
//
//import java.net.URL;
//import java.time.Duration;
//
///**
// * Appium Configuration
// * Creates AppiumDriver instances for Android & iOS
// * using TestConfig values
// */
//public class AppiumConfig {
//
//    /**
//     * Entry point to create driver
//     */
//    public static AppiumDriver createDriver() throws Exception {
//        TestConfig.printConfiguration();
//
//        URL serverUrl = new URL(TestConfig.APPIUM_SERVER_URL);
//
//        if (TestConfig.isAndroid()) {
//            return createAndroidDriver(serverUrl);
//        } else {
//            return createIOSDriver(serverUrl);
//        }
//    }
//
//    // ═══════════════════════════════════════════════════════════════
//    // 🤖 ANDROID DRIVER
//    // ═══════════════════════════════════════════════════════════════
//
//    private static AndroidDriver createAndroidDriver(URL serverUrl) {
//        System.out.println("\n🤖 === ANDROID DRIVER SETUP ===");
//
//        UiAutomator2Options options = new UiAutomator2Options()
//                .setPlatformName("Android")
//                .setAutomationName("UiAutomator2")
//                .setDeviceName(TestConfig.getDeviceName())
//                .setUdid(TestConfig.getUdid())
//                .setPlatformVersion(TestConfig.getPlatformVersion())
//                .setApp(TestConfig.getAppPath()) // 🔴 WAS MISSING
//                .setAppPackage(TestConfig.ANDROID_APP_PACKAGE)
//                .setAppActivity(TestConfig.ANDROID_APP_ACTIVITY)
//                .setNoReset(TestConfig.NO_RESET)
//                .setNewCommandTimeout(
//                        Duration.ofSeconds(TestConfig.COMMAND_TIMEOUT_SECONDS));
//
//        // Optional but useful (from your JSON)
//        options.setCapability("appium:connectHardwareKeyboard", true);
//
//        System.out.println("✅ Android Driver Ready");
//        return new AndroidDriver(serverUrl, options);
//    }
//
//    // ═══════════════════════════════════════════════════════════════
//    // 🍎 iOS DRIVER
//    // ═══════════════════════════════════════════════════════════════
//
//    private static IOSDriver createIOSDriver(URL serverUrl) {
//        System.out.println("\n🍎 === iOS DRIVER SETUP ===");
//
//        XCUITestOptions options = new XCUITestOptions()
//                .setPlatformName("iOS")
//                .setAutomationName("XCUITest")
//                .setDeviceName(TestConfig.getDeviceName())
//                .setPlatformVersion(TestConfig.getPlatformVersion())
//                .setApp(TestConfig.getAppPath())
//                .setBundleId(TestConfig.IOS_BUNDLE_ID)
//                .setNoReset(TestConfig.NO_RESET)
//                .setNewCommandTimeout(
//                        Duration.ofSeconds(TestConfig.IOS_NEW_COMMAND_TIMEOUT));
//
//        // Set UDID only when needed
//        if (!"auto".equalsIgnoreCase(TestConfig.getUdid())) {
//            options.setUdid(TestConfig.getUdid());
//        }
//
//        // ✅ FROM YOUR JSON
//        options.setWdaLaunchTimeout(
//                Duration.ofMillis(TestConfig.IOS_WDA_LAUNCH_TIMEOUT));
//        options.setWdaConnectionTimeout(
//                Duration.ofMillis(TestConfig.IOS_WDA_CONNECTION_TIMEOUT));
//        options.setCapability(
//                "appium:ioInstallPause",
//                TestConfig.IOS_IO_INSTALL_PAUSE);
//
//        System.out.println("✅ iOS Driver Ready");
//        return new IOSDriver(serverUrl, options);
//    }
//}
