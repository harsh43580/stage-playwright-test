/*
 * LambdaTest Playwright — Android Real Device Test (Java)
 * Validates 29 Playwright commands on a real Android device via chromium.connect()
 * PROD ONLY.
 *
 * Prerequisites:
 *   - Java 11+ installed
 *   - Maven installed
 *   - Run: mvn clean compile
 *
 * Env vars required:
 *   LT_USERNAME, LT_ACCESS_KEY
 *
 * How to run:
 *   mvn test -DsuiteXmlFile=src/test/resources/testng.xml
 *   mvn --% exec:java -Dexec.mainClass=com.lambdatest.AndroidTest -q
 *
 * Test website: https://myweb-two-tawny-vazidpw.vercel.app/forms
 *
 * 29 Commands tested:
 *   goto, dismissNotificationPrompt, waitForTimeout, consoleLogs(10), terminalLogs(5),
 *   networkLogs(3), commandLogs(5), setDefaultTimeout, setDefaultNavigationTimeout,
 *   waitForSelector, isVisible, expect.toBeVisible, click, fill, textContent,
 *   evaluate, scrollIntoViewIfNeeded, queryCount, getByText, getByTestId,
 *   getAttribute, selectOption, filter(hasText), allTextContents,
 *   click(checkbox), click(submit), page.url, goto(2nd), waitForURL,
 *   evaluate(complex)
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
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.microsoft.playwright.options.WaitUntilState;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AndroidTest {

    // ===================== CONFIGURATION =====================
    private static final String USER              = Env.get("LT_USERNAME");
    private static final String ACCESS_KEY        = Env.get("LT_ACCESS_KEY");
    private static final String PLAYWRIGHT_VERSION = "1.53.0";
    private static final String WS_BASE            = "wss://cdp.lambdatest.com/playwright";

    // Test page URLs
    private static final String FORMS_URL = "https://myweb-two-tawny-vazidpw.vercel.app/forms";
    private static final String HOME_URL  = "https://myweb-two-tawny-vazidpw.vercel.app/";

    // Selectors
    private static final String FIRST_NAME_SEL  = "[data-testid=\"first-name-input\"]";
    private static final String COUNTRY_SEL     = "[data-testid=\"country-select\"]";
    private static final String CHECKBOX_SEL    = "[data-testid=\"terms-checkbox\"]";
    private static final String SUBMIT_BTN_TEXT = "Submit Form";
    // =========================================================

    private int passed = 0;
    private int failed = 0;

    public static void main(String[] args) {
        new AndroidTest().androidCommands();
    }

    @Test(description = "Validates 29 Playwright commands on a real Android device")
    public void androidCommands() {
        Gson gson = new GsonBuilder().disableHtmlEscaping().create();

        // Build capabilities for LambdaTest session
        Map<String, Object> ltOptions = new LinkedHashMap<>();
        ltOptions.put("user", USER);
        ltOptions.put("accessKey", ACCESS_KEY);
        ltOptions.put("platformName", "android");
        ltOptions.put("deviceName", ".*");
        ltOptions.put("isRealMobile", true);
        ltOptions.put("build", "PROD — Android Commands (Java)");
        ltOptions.put("name", "java-android-commands-prod");
        ltOptions.put("network", true);
        ltOptions.put("video", true);
        ltOptions.put("console", true);
        ltOptions.put("terminal", true);
        ltOptions.put("playwrightClientVersion", PLAYWRIGHT_VERSION);

        Map<String, Object> capabilities = new LinkedHashMap<>();
        capabilities.put("LT:Options", ltOptions);

        String capsJson = gson.toJson(capabilities);
        String wsEndpoint = WS_BASE + "?capabilities="
            + URLEncoder.encode(capsJson, StandardCharsets.UTF_8);

        System.out.println("Android Commands (Java + chromium.connect + PROD)\n");

        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().connect(wsEndpoint,
                new BrowserType.ConnectOptions().setTimeout(120_000));
            System.out.println("Connected! Contexts: " + browser.contexts().size());

            // Android pattern: reuse existing context and page from LambdaTest
            BrowserContext context = browser.contexts().isEmpty()
                ? browser.newContext() : browser.contexts().get(0);
            Page page = context.pages().isEmpty()
                ? context.newPage() : context.pages().get(0);

            // Declared at top so click(submit) step can reference it
            final Locator[] submitBtnHolder = new Locator[1];

            // ===== 29 PLAYWRIGHT COMMANDS =====

            step("goto", () -> page.navigate(FORMS_URL,
                new Page.NavigateOptions()
                    .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
                    .setTimeout(45000)));

            step("dismissNotificationPrompt", () -> dismissChromeNotificationPrompt(page));

            step("waitForTimeout", () -> page.waitForTimeout(2000));

            // -- Console Logs (10 commands: 3 log, 2 warn, 3 error, 2 info) --
            step("consoleLogs (10 commands)", () -> {
                page.evaluate("(msg) => console.log(msg)", "Console LOG test 1 - Java Android");
                page.evaluate("(msg) => console.log(msg)", "Console LOG test 2 - Java Android");
                page.evaluate("(msg) => console.log(msg)", "Console LOG test 3 - LambdaTest integration");
                page.evaluate("(msg) => console.warn(msg)", "Console WARN test 1 - Warning log");
                page.evaluate("(msg) => console.warn(msg)", "Console WARN test 2 - Android warning");
                page.evaluate("(msg) => console.error(msg)", "Console ERROR test 1 - Error log");
                page.evaluate("(msg) => console.error(msg)", "Console ERROR test 2 - Android error");
                page.evaluate("(msg) => console.error(msg)", "Console ERROR test 3 - Critical error");
                page.evaluate("(msg) => console.info(msg)", "Console INFO test 1 - Info log");
                page.evaluate("(msg) => console.info(msg)", "Console INFO test 2 - Android info");
                System.out.println("  10 console commands executed (3 log, 2 warn, 3 error, 2 info)");
            });

            // -- Terminal Logs (5 entries: log, debug, warn, error, trace) --
            step("terminalLogs (5 entries)", () -> {
                page.evaluate("() => {"
                    + "console.log('[TERMINAL] App initialized — Java Android test');"
                    + "console.debug('[TERMINAL] Debug: DOM ready, elements loaded');"
                    + "console.warn('[TERMINAL] Deprecation: legacy API in use');"
                    + "console.error('[TERMINAL] TypeError: simulated runtime error');"
                    + "console.trace('[TERMINAL] Stack trace marker');"
                    + "}");
                System.out.println("  5 terminal log entries emitted (log, debug, warn, error, trace)");
            });

            // -- Network Logs (3 requests: GET fetch, POST fetch, XHR) --
            step("networkLogs (3 requests)", () -> {
                Object getResult = page.evaluate("() => fetch('https://jsonplaceholder.typicode.com/posts/1')"
                    + ".then(r => r.json()).then(d => ({ type: 'GET', status: 'ok', id: d.id }))"
                    + ".catch(e => ({ type: 'GET', status: 'error', msg: e.message }))");
                System.out.println("  GET /posts/1: " + gson.toJson(getResult));

                Object postResult = page.evaluate("() => fetch('https://jsonplaceholder.typicode.com/posts', {"
                    + "method: 'POST', headers: { 'Content-Type': 'application/json' },"
                    + "body: JSON.stringify({ title: 'Java Test', body: 'network log', userId: 1 })"
                    + "}).then(r => r.json()).then(d => ({ type: 'POST', status: 'ok', id: d.id }))"
                    + ".catch(e => ({ type: 'POST', status: 'error', msg: e.message }))");
                System.out.println("  POST /posts: " + gson.toJson(postResult));

                Object xhrResult = page.evaluate("() => new Promise((resolve) => {"
                    + "const xhr = new XMLHttpRequest();"
                    + "xhr.open('GET', 'https://jsonplaceholder.typicode.com/users/1');"
                    + "xhr.onload = () => resolve({ type: 'XHR', status: xhr.status, name: JSON.parse(xhr.responseText).name });"
                    + "xhr.onerror = () => resolve({ type: 'XHR', status: 'error' });"
                    + "xhr.send(); })");
                System.out.println("  XHR /users/1: " + gson.toJson(xhrResult));
            });

            // -- Command Logs (5 evaluates: title, url, userAgent, elementCount, viewport) --
            step("commandLogs (5 evaluates)", () -> {
                page.evaluate("() => document.title");
                page.evaluate("() => window.location.href");
                page.evaluate("() => navigator.userAgent");
                page.evaluate("() => document.querySelectorAll('*').length");
                page.evaluate("() => window.innerWidth + 'x' + window.innerHeight");
                System.out.println("  5 evaluate commands executed (title, url, userAgent, elementCount, viewport)");
            });

            step("setDefaultTimeout", () -> page.setDefaultTimeout(15000));

            step("setDefaultNavigationTimeout", () ->
                page.setDefaultNavigationTimeout(30000));

            step("waitForSelector", () -> page.waitForSelector(FIRST_NAME_SEL,
                new Page.WaitForSelectorOptions()
                    .setState(WaitForSelectorState.VISIBLE)
                    .setTimeout(15000)));

            step("isVisible", () -> {
                boolean visible = page.locator(FIRST_NAME_SEL).isVisible();
                System.out.println("  result: " + visible);
            });

            step("expect.toBeVisible", () ->
                PlaywrightAssertions.assertThat(page.locator(FIRST_NAME_SEL))
                    .isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10000)));

            step("click", () -> page.locator(FIRST_NAME_SEL).click());

            step("fill", () -> {
                page.locator(FIRST_NAME_SEL).fill("TestFirstName");
                page.waitForTimeout(500);
            });

            step("textContent", () -> {
                String text = page.locator("h1").first().textContent();
                System.out.println("  result: " + text);
            });

            step("evaluate", () -> {
                Object title = page.evaluate("() => document.title");
                System.out.println("  result: " + title);
            });

            step("scrollIntoViewIfNeeded", () ->
                page.locator(CHECKBOX_SEL).scrollIntoViewIfNeeded());

            step("queryCount", () -> {
                int count = page.locator("input").count();
                System.out.println("  result: " + count);
            });

            step("getByText", () -> {
                submitBtnHolder[0] = page.getByText(SUBMIT_BTN_TEXT);
                System.out.println("  visible: " + submitBtnHolder[0].isVisible());
            });

            step("getByTestId", () -> {
                Locator lastNameInput = page.getByTestId("last-name-input");
                lastNameInput.scrollIntoViewIfNeeded();
                page.waitForTimeout(500);
                if (lastNameInput.isVisible()) lastNameInput.fill("TestLastName");
            });

            step("getAttribute", () -> {
                String id = page.locator(FIRST_NAME_SEL).getAttribute("id");
                System.out.println("  result: " + id);
            });

            step("selectOption", () -> {
                Locator countryDropdown = page.locator(COUNTRY_SEL);
                countryDropdown.scrollIntoViewIfNeeded();
                countryDropdown.selectOption("fr");
                page.waitForTimeout(500);
            });

            step("filter (hasText)", () -> {
                boolean visible = page.locator("label")
                    .filter(new Locator.FilterOptions().setHasText("Terms"))
                    .isVisible();
                System.out.println("  visible: " + visible);
            });

            step("allTextContents", () ->
                System.out.println("  result: " + page.locator("label").allTextContents()));

            step("click (checkbox)", () -> {
                Locator checkbox = page.locator(CHECKBOX_SEL);
                checkbox.scrollIntoViewIfNeeded();
                page.waitForTimeout(500);
                if (checkbox.isVisible())
                    checkbox.click(new Locator.ClickOptions().setForce(true));
            });

            step("click (submit)", () -> {
                if (submitBtnHolder[0] == null)
                    throw new RuntimeException("submitBtn not set — getByText step may have failed");
                submitBtnHolder[0].scrollIntoViewIfNeeded();
                page.waitForTimeout(500);
                submitBtnHolder[0].click(new Locator.ClickOptions().setForce(true));
                page.waitForTimeout(1000);
            });

            step("page.url", () ->
                System.out.println("  result: " + page.url()));

            step("goto (2nd)", () -> page.navigate(HOME_URL,
                new Page.NavigateOptions()
                    .setWaitUntil(WaitUntilState.DOMCONTENTLOADED)
                    .setTimeout(45000)));

            step("waitForURL", () -> page.waitForURL(
                "**/myweb-two-tawny-vazidpw.vercel.app/**",
                new Page.WaitForURLOptions().setTimeout(10000)));

            step("evaluate (complex)", () -> {
                Object result = page.evaluate(
                    "() => ({ title: document.title, url: window.location.href, "
                    + "elementCount: document.querySelectorAll('*').length })");
                System.out.println("  result: " + gson.toJson(result));
            });

            // ===== RESULTS =====
            int total = passed + failed;
            System.out.println("\n========================================");
            System.out.printf("RESULTS: %d PASSED, %d FAILED out of %d%n", passed, failed, total);
            if (failed == 0) System.out.println("ALL 29 COMMANDS: PASSED");
            System.out.println("========================================");

            // Set test status on LambdaTest dashboard
            String status = failed == 0 ? "passed" : "failed";
            String remark = failed == 0
                ? "All " + total + " commands passed"
                : failed + " failed, " + passed + " passed";
            try {
                page.evaluate("(_) => {}", "lambdatest_action: " + gson.toJson(
                    Map.of("action", "setTestStatus",
                           "arguments", Map.of("status", status, "remark", remark))));
            } catch (Exception ignored) { }

            browser.close();
        }

        if (failed > 0) {
            Assert.fail(failed + " failed, " + passed + " passed");
        }
    }

    /**
     * Dismisses Chrome's native "Notifications make things easier" priming
     * dialog if it appears after page load. Safe no-op if it never shows.
     */
    static void dismissChromeNotificationPrompt(Page page) {
        Locator noThanks = page.getByText("No thanks");
        try {
            noThanks.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(4000));
            noThanks.click();
            page.waitForTimeout(500);
            System.out.println("  notification prompt dismissed");
        } catch (Exception e) {
            System.out.println("  no notification prompt appeared, continuing");
        }
    }

    // Step runner: executes a command and tracks pass/fail
    void step(String name, Runnable command) {
        System.out.println("--- " + name + " ---");
        try {
            command.run();
            System.out.println(name + ": PASSED");
            passed++;
        } catch (Throwable error) {
            String message = error.getMessage() != null
                ? error.getMessage().split("\n")[0]
                : error.toString();
            System.out.println(name + ": FAILED — " + message);
            failed++;
        }
    }
}