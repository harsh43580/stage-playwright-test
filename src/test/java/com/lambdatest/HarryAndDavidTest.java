/*
 * LambdaTest Playwright — Android Real Device
 * Navigates to Harry & David UAT site and dismisses the Chrome
 * notification priming popup ("No thanks" / "Continue") if it appears.
 * PROD ONLY.
 *
 * Run:
 *   mvn test -DsuiteXmlFile=src/test/resources/testng.xml
 *   mvn --% exec:java -Dexec.mainClass=com.lambdatest.HarryAndDavidTest -q
 */

package com.lambdatest;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.microsoft.playwright.options.WaitUntilState;
import org.testng.annotations.Test;

public class HarryAndDavidTest {

    private static final String USER       = Env.get("LT_USERNAME");
    private static final String ACCESS_KEY = Env.get("LT_ACCESS_KEY");
    private static final String WS_BASE    = "wss://cdp.lambdatest.com/playwright";
    private static final String SITE_URL   = "https://uat-1-harryanddavid-astro.18f.tech/";

    public static void main(String[] args) {
        new HarryAndDavidTest().harryAndDavidPopupCheck();
    }

    @Test(description = "Navigates to Harry & David UAT and dismisses the Chrome notification popup")
    public void harryAndDavidPopupCheck() {
        Gson gson = new GsonBuilder().disableHtmlEscaping().create();

        Map<String, Object> ltOptions = new LinkedHashMap<>();
        ltOptions.put("user", USER);
        ltOptions.put("accessKey", ACCESS_KEY);
        ltOptions.put("platformName", "android");
        ltOptions.put("deviceName", "Galaxy S23");
        ltOptions.put("isRealMobile", true);
        ltOptions.put("build", "PROD — Harry & David Popup Handling");
        ltOptions.put("name", "harryanddavid-popup-check");
        ltOptions.put("video", true);
        ltOptions.put("console", true);
        ltOptions.put("playwrightClientVersion", "1.53.0");

        Map<String, Object> capabilities = new LinkedHashMap<>();
        capabilities.put("LT:Options", ltOptions);

        String capsJson = gson.toJson(capabilities);
        String wsEndpoint = WS_BASE + "?capabilities="
            + URLEncoder.encode(capsJson, StandardCharsets.UTF_8);

        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().connect(wsEndpoint,
                new BrowserType.ConnectOptions().setTimeout(120_000));

            BrowserContext context = browser.contexts().isEmpty()
                ? browser.newContext() : browser.contexts().get(0);
            Page page = context.pages().isEmpty()
                ? context.newPage() : context.pages().get(0);

            System.out.println("Navigating to " + SITE_URL);
            page.navigate(SITE_URL, new Page.NavigateOptions()
                .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
                .setTimeout(45000));

            dismissNotificationPopup(page);

            page.waitForTimeout(2000);
            System.out.println("Current URL: " + page.url());
            System.out.println("Title: " + page.evaluate("() => document.title"));

            browser.close();
        }
    }

    // Handles Chrome's "Notifications make things easier" popup
    static void dismissNotificationPopup(Page page) {
        Locator noThanks = page.getByText("No thanks");
        try {
            noThanks.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(5000));
            noThanks.click();
            page.waitForTimeout(500);
            System.out.println("Popup dismissed (No thanks clicked)");
        } catch (Exception e) {
            System.out.println("No popup appeared — continuing");
        }
    }
}